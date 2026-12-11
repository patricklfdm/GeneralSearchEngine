package io.github.patricklfdm.generalsearch.replication;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipFormat.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipValidation.require;

/** One bounded inactive generation, including exact writes and explicitly authorized retirement. */
final class MembershipGenerationFiles implements AutoCloseable {
    static final String PENDING="selector.pending.gsr";
    @FunctionalInterface interface Guard {void check() throws IOException;}
    private final Path parent,directory,path;
    private final String slot;
    private final MembershipResources resources;
    private final List<MembershipResources.Lease> leases=new ArrayList<>();
    private final Map<String,MembershipResources.Lease> parts=new HashMap<>();
    private final Map<String,FileIdentity> files=new TreeMap<>();
    private Object pathKey;
    private FileIdentity pending;
    private boolean exists;
    private String reservedPlan;
    private MembershipResources.Lease completionImage;

    MembershipGenerationFiles(Path parent,String active,MembershipResources resources) throws IOException {
        this(parent,active,resources,null);
    }
    MembershipGenerationFiles(Path parent,String active,MembershipResources resources,MembershipResources.GenerationReload reload)throws IOException {
        this.parent=parent;this.resources=resources;slot=active.equals("a")?"b":"a";
        directory=parent.resolve(MembershipCurrentGeneration.DIRECTORY);path=directory.resolve(slot);
        try{capture();reserve(null,null,reload);}catch(IOException | RuntimeException | Error error){close();throw error;}
    }
    List<MembershipResources.Lease> reservations(){return List.copyOf(leases);}
    boolean exists(){return exists;}
    boolean reservePublicationImage() {
        if(completionImage==null)return false;
        completionImage.reserveApplicationMaximum();return true;
    }
    boolean pending(){return pending!=null;}
    String slot(){return slot;}
    /** Bind the already verified predecessor to this exact inventory. The journal checks
     * the physical files, including every image, before calling this guard. */
    Guard pinCompleteInventory() {
        require(exists && !pending() && files.containsKey(MembershipCurrentGeneration.MANIFEST),"complete inactive generation required");
        Object originalDirectory=pathKey;
        var originals=Map.copyOf(files);
        return ()->require(exists && !pending() && originalDirectory.equals(pathKey) && originals.equals(files),
                "covered predecessor inventory changed");
    }
    boolean incompleteOrSelected(String selected,long currentIndex) throws IOException {
        if(!exists)return false;
        if(!files.containsKey(MembershipCurrentGeneration.MANIFEST))return true;
        try{
            var value=decode(AdmissionPaths.read(path.resolve(MembershipCurrentGeneration.MANIFEST),65536),"records","GENERATION").value();
            return selected!=null && selected.equals(value.get("selection")) && number(object(value.get("cut")).get("index"))>=currentIndex;
        }
        catch(IllegalArgumentException error){return true;}
    }
    static long limit(String name) {
        if(name.matches("[0-9a-f]{64}\\.image"))return MembershipResources.Unit.APPLICATION.bytes;
        return switch(name){case "source.gscp"->MembershipResources.Unit.GENERATION.bytes;case "generation.gsr","selected.gsr"->65536;
            case "ancestry.gsr"->96*1024;case MembershipSelectedSources.FILE->MembershipSelectedSources.MAXIMUM;case MembershipSelectionCoverage.FILE->MembershipSelectionCoverage.MAXIMUM;
            case "basis.gsr","adopted-certificate.gsr"->16384;case "promise.gsr","owned-tail.gsr"->8192;default->throw new IllegalArgumentException("unknown staged generation file");};
    }
    private void capture() throws IOException {
        files.clear();exists=Files.exists(path,LinkOption.NOFOLLOW_LINKS);pathKey=exists?key(path):null;
        if(exists) {
            long metadata=0;
            for(String name:children(path,32)) {
                Path file=path.resolve(name);long maximum=limit(name);byte[] bytes=AdmissionPaths.read(file,Math.toIntExact(maximum));
                if(!name.endsWith(".image")){metadata+=bytes.length;require(metadata<=MembershipResources.Unit.GENERATION.bytes,"staged generation metadata capacity");}
                files.put(name,inspect(file,bytes.length,hash(bytes)));
            }
        }
        Path selector=parent.resolve(PENDING);pending=null;
        if(Files.exists(selector,LinkOption.NOFOLLOW_LINKS)) {byte[] bytes=AdmissionPaths.read(selector,4096);pending=inspect(selector,bytes.length,hash(bytes));}
    }
    void check() throws IOException {
        MembershipImageChecks.verify(this::checkFiles);
    }
    void checkFiles(MembershipImageChecks checks) throws IOException {
        require(exists==Files.exists(path,LinkOption.NOFOLLOW_LINKS),"inactive generation changed");
        if(exists) {
            require(pathKey.equals(key(path)) && children(path,32).equals(files.keySet()),"inactive generation inventory changed");
            for(var row:files.entrySet())checks.check(path.resolve(row.getKey()),row.getValue(),"inactive generation inode changed");
        }
        require((pending!=null)==Files.exists(parent.resolve(PENDING),LinkOption.NOFOLLOW_LINKS),"pending selector changed");
        if(pending!=null)require(pending.equals(inspect(parent.resolve(PENDING),pending.bytes(),pending.digest())),"pending selector inode changed");
    }
    private void reserve(MembershipGenerationPlan plan) {
        reserve(plan,null);
    }
    private void reserve(MembershipGenerationPlan plan,MembershipResources.Lease publication) {
        reserve(plan,publication,null);
    }
    private void reserve(MembershipGenerationPlan plan,MembershipResources.Lease publication,MembershipResources.GenerationReload reload) {
        if(!exists && plan==null)return;
        long metadata=plan==null?files.entrySet().stream().filter(e->!e.getKey().endsWith(".image")).mapToLong(e->e.getValue().bytes()).sum():plan.metadata;
        var required=new LinkedHashMap<String,MembershipResources.StorageReservation>();
        required.put("metadata",new MembershipResources.StorageReservation(MembershipResources.Unit.GENERATION,slot,Math.max(1,metadata)));
        var images=new TreeMap<String,Long>();
        if(plan==null) {
            for(var file:files.entrySet())if(file.getKey().endsWith(".image"))images.put(file.getKey(),Math.max(1,file.getValue().bytes()));
        }else for(var file:plan.files.entrySet())if(file.getKey().endsWith(".image"))images.put(file.getKey(),(long)file.getValue().length);
        images.forEach((name,bytes)->required.put(name,new MembershipResources.StorageReservation(
                MembershipResources.Unit.APPLICATION,"generation-"+slot+":"+name,bytes)));
        require(required.keySet().containsAll(parts.keySet()),"generation reservation cannot drop original parts");
        var growth=new LinkedHashMap<MembershipResources.Lease,Long>();var additions=new ArrayList<MembershipResources.StorageReservation>();
        var names=new ArrayList<String>();
        required.forEach((name,row)->{var lease=parts.get(name);
            if(lease==null){names.add(name);additions.add(row);}else growth.put(lease,row.bytes());});
        MembershipResources.StorageReservation image=null;
        if(publication!=null) {
            String name=images.keySet().stream().filter(key->!parts.containsKey(key)).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("generation completion requires a new image"));
            image=required.get(name);
        }
        var acquired=reload!=null?additions.stream().map(row->reload.claim(row.unit(),row.owner(),row.bytes())).toList():
                publication==null?resources.extendGeneration(growth,additions):resources.extendGeneration(growth,additions,publication,image);
        for(int n=0;n<names.size();n++){var lease=acquired.get(n);parts.put(names.get(n),lease);leases.add(lease);}
        if(completionImage==null && !images.isEmpty())completionImage=parts.get(images.firstKey());
        reservedPlan=plan==null?null:plan.manifest.digest();
    }
    void checkPlan(MembershipGenerationPlan plan) throws IOException {
        require(plan.manifest.value().get("generation").equals(slot),"installation slot");check();
        require(plan.files.keySet().containsAll(files.keySet()),"unexpected staged generation file");
        // A valid older generation is not staging space. It must first pass governing-floor retirement.
        if(files.containsKey(MembershipCurrentGeneration.MANIFEST)) {
            byte[] bytes=AdmissionPaths.read(path.resolve(MembershipCurrentGeneration.MANIFEST),65536);
            require(prefix(bytes,plan.manifest.bytes()),"inactive generation requires retirement or exact original install");
        }
        for(var row:files.entrySet())require(prefix(AdmissionPaths.read(path.resolve(row.getKey()),Math.toIntExact(limit(row.getKey()))),plan.files.get(row.getKey())),"staged generation differs from original plan");
        if(pending!=null)require(prefix(AdmissionPaths.read(parent.resolve(PENDING),4096),plan.selector.bytes()),"pending selector differs from original plan");
    }
    private void ensureReserved(MembershipGenerationPlan plan) {
        // Adoption holds this exact reservation across PROMISE force. Never release and
        // reacquire it after the bound was persisted: another user could take that space.
        if(!plan.manifest.digest().equals(reservedPlan))reserve(plan);
    }
    void reservePlan(MembershipGenerationPlan plan) throws IOException {checkPlan(plan);ensureReserved(plan);}
    void reservePlan(MembershipGenerationPlan plan,MembershipResources.Lease publication)throws IOException {
        checkPlan(plan);
        if(publication==null)ensureReserved(plan);else reserve(plan,publication);
    }
    void install(MembershipGenerationPlan plan,byte[] previousSelector,Guard owner,Guard oldGeneration,MembershipBallotAllocator.Cut cut) throws IOException {
        checkPlan(plan);owner.check();oldGeneration.check();ensureReserved(plan);cut.at("INSTALL_RESERVED");owner.check();oldGeneration.check();
        if(!exists)Files.createDirectory(path);capture();cut.at("INSTALL_DIRECTORY_CREATED");
        // The full manifest is the exact resumption plan; no replacement source is accepted after any prefix is written.
        complete(path.resolve(MembershipCurrentGeneration.MANIFEST),plan.manifest.bytes(),"INSTALL_MANIFEST",owner,cut);
        for(var file:plan.files.entrySet())if(!file.getKey().equals(MembershipCurrentGeneration.MANIFEST))
            complete(path.resolve(file.getKey()),file.getValue(),file.getKey().endsWith(".image")?"INSTALL_IMAGE":"INSTALL_MEMBER",owner,cut);
        require(children(path,32).equals(plan.files.keySet()),"installed generation inventory");
        for(Object row:list(plan.manifest.value().get("files"))) {
            var file=object(row);inspect(path.resolve((String)file.get("path")),number(file.get("size")),(String)file.get("sha256"));
        }
        inspect(path.resolve(MembershipCurrentGeneration.MANIFEST),plan.manifest.bytes().length,plan.manifest.digest());
        oldGeneration.check();owner.check();AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(directory);cut.at("INSTALL_GENERATION_FORCED");
        complete(parent.resolve(PENDING),plan.selector.bytes(),"INSTALL_SELECTOR",owner,cut);oldGeneration.check();owner.check();
        AdmissionPaths.exact(parent.resolve(MembershipCurrentGeneration.SELECTOR),previousSelector);
        Files.move(parent.resolve(PENDING),parent.resolve(MembershipCurrentGeneration.SELECTOR),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        capture();cut.at("INSTALL_SELECTOR_RENAMED");owner.check();AdmissionPaths.forceDirectory(parent);cut.at("INSTALL_PARENT_FORCED");
        AdmissionPaths.exact(parent.resolve(MembershipCurrentGeneration.SELECTOR),plan.selector.bytes());check();
    }
    Map<String,byte[]> originalFiles() throws IOException {
        check();require(exists && !pending(),"complete inactive generation required");var result=new TreeMap<String,byte[]>();
        for(var file:files.entrySet())result.put(file.getKey(),AdmissionPaths.read(path.resolve(file.getKey()),Math.toIntExact(limit(file.getKey()))));
        check();return result;
    }
    /** Read a complete original inactive generation under its actual journal owner.
     * A partial install is never a historical proof and creates no force observation. */
    MembershipCapsule verifiedOriginal(MembershipGrantJournal.HistoryRead owner)throws IOException {
        var originals=originalFiles();
        require(originals.containsKey("generation.gsr") && originals.containsKey("source.gscp"),"complete inactive history required");
        var manifest=decode(originals.get("generation.gsr"),"records","GENERATION");
        var packet=MembershipSourcePacket.decode(originals.get("source.gscp"));var images=new TreeMap<String,byte[]>();
        packet.images().keySet().forEach(h->images.put(h,originals.get(h+".image")));
        var copy=new RetainedCopy(this,owner,manifest,packet,originals);
        try {
            var root=decode(AdmissionPaths.read(parent.resolve("root.gsr"),16384),"records","ROOT");
            var capsule=MembershipCapsule.verifyStored(root,packet,images,copy);
            MembershipFloor.Copy.validateMaterialization(manifest,capsule,owner.identity(),originals);copy.check(root,packet);return capsule;
        }finally {copy.active=false;}
    }
    static final class RetainedCopy implements MembershipCapsule.StoredCopy {
        private final MembershipGenerationFiles source;
        private final MembershipGrantJournal.HistoryRead owner;
        private final Decoded manifest;
        private final MembershipSourcePacket packet;
        private final Map<String,byte[]> originals;
        private boolean active=true;
        private RetainedCopy(MembershipGenerationFiles source,MembershipGrantJournal.HistoryRead owner,Decoded manifest,
                MembershipSourcePacket packet,Map<String,byte[]> originals) {
            this.source=source;this.owner=owner;this.manifest=manifest;this.packet=packet;this.originals=originals;
        }
        public void check(Decoded root,MembershipSourcePacket packet)throws IOException {
            require(active,"inactive history expired");owner.check();source.check();
            require(source.parent.equals(owner.directory()) && root.rootDigest().equals(owner.root().manifestDigest())
                    && manifest.value().get("generation").equals(source.slot) && Arrays.equals(this.packet.bytes(),packet.bytes()),"inactive history binding");
            owner.generation(manifest);
        }
        public byte[] ancestry(){require(active,"inactive history expired");return originals.getOrDefault("ancestry.gsr",new byte[0]).clone();}
        public Optional<byte[]> coverage(){require(active,"inactive history expired");return Optional.ofNullable(originals.get(MembershipSelectionCoverage.FILE)).map(byte[]::clone);}
        public Decoded record(String name,String kind) {
            require(active && Set.of("promise.gsr","selected.gsr").contains(name) && originals.containsKey(name),"inactive history record scope");
            return decode(originals.get(name),"records",kind);
        }
    }
    void forceOriginal(MembershipBallotAllocator.Cut cut) throws IOException {
        check();for(String name:files.keySet())force(path.resolve(name));AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(directory);
        cut.at("RETIREMENT_OLD_FILES_FORCED");check();
    }
    void deleteAuthorized(Decoded retirement,Guard owner,MembershipBallotAllocator.Cut cut) throws IOException {
        check();require(!pending(),"retirement cannot cross pending selector");var expected=new TreeMap<String,Map<String,Object>>();
        String prefix="generations/"+slot+"/";
        for(Object row:list(retirement.value().get("files"))) {
            var file=object(row);String name=(String)file.get("path");require(name.startsWith(prefix),"retirement names active or unrelated path");
            String member=name.substring(prefix.length());limit(member);require(expected.putIfAbsent(member,file)==null,"duplicate retirement path");
        }
        if(!exists)return;
        require(expected.keySet().containsAll(files.keySet()),"retirement unlisted original file");
        // All remaining bytes are checked before deleting any, not one file at a time only.
        for(var file:files.entrySet()) {
            var original=expected.get(file.getKey());require(file.getValue().bytes()==number(original.get("size")) && file.getValue().digest().equals(original.get("sha256")),"retirement original bytes changed");
        }
        owner.check();check();cut.at("RETIREMENT_DELETE_VALIDATED");owner.check();check();
        for(String name:new TreeSet<>(files.keySet())) {
            owner.check();check();Files.delete(path.resolve(name));capture();AdmissionPaths.forceDirectory(path);
            cut.at("RETIREMENT_FILE_DELETED");owner.check();check();
        }
        owner.check();check();Files.delete(path);capture();AdmissionPaths.forceDirectory(directory);cut.at("RETIREMENT_DIRECTORY_DELETED");owner.check();check();close();
    }
    private static boolean prefix(byte[] actual,byte[] expected) {return actual.length<=expected.length && Arrays.equals(actual,Arrays.copyOf(expected,actual.length));}
    private void complete(Path file,byte[] bytes,String event,Guard owner,MembershipBallotAllocator.Cut cut) throws IOException {
        owner.check();check();
        if(Files.exists(file,LinkOption.NOFOLLOW_LINKS))require(prefix(AdmissionPaths.read(file,bytes.length),bytes),"generation member changed from exact prefix");
        try(var channel=MembershipFileAccess.open(file,StandardOpenOption.CREATE,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS)) {
            channel.position(channel.size());AdmissionPaths.write(channel,Arrays.copyOfRange(bytes,Math.toIntExact(channel.size()),bytes.length));
            capture();cut.at(event+"_WRITTEN");check();owner.check();channel.force(true);cut.at(event+"_FORCED");check();owner.check();
        }
        AdmissionPaths.exact(file,bytes);capture();
    }
    @Override public void close(){leases.forEach(MembershipResources.Lease::close);leases.clear();parts.clear();reservedPlan=null;completionImage=null;}
}
