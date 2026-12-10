package io.github.patricklfdm.generalsearch.replication;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipFormat.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipContext.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipBasisSources.*;
import static io.github.patricklfdm.generalsearch.replication.MembershipValidation.require;

/** One retained governing floor; explicit release relinquishes authority before bounded cleanup. */
final class MembershipFloorFiles implements AutoCloseable {
    static final String DIRECTORY="floor-copies", PROPOSAL="proposal.gsr", FLOOR="floor.gsr", RELEASE="release.gsr", LOCAL="local.gsr";
    private final Path parent,path;
    private final MembershipRoot root;
    private final MembershipIdentity local;
    private final MembershipResources resources;
    private final MembershipCurrentGeneration.Verifier verifier;
    private final MembershipGrantJournal.HistoryRead historyOwner;
    private final boolean releaseEnabled;
    private final List<MembershipResources.Lease> leases=new ArrayList<>();
    private final Map<String,MembershipResources.Lease> copyLeases=new HashMap<>();
    @FunctionalInterface interface Handoff {void forced(MembershipFloor.Copy copy)throws IOException;}
    private final Map<String,FileIdentity> files=new TreeMap<>();
    private final Map<String,Object> directories=new TreeMap<>();
    private Object pathKey;
    private boolean exists;
    private String reserved;
    private MembershipCurrentGeneration pinned;

    MembershipFloorFiles(Path parent,MembershipRoot root,MembershipIdentity local,MembershipResources resources,
            MembershipCurrentGeneration.Verifier verifier) throws IOException {
        this(parent,root,local,resources,verifier,false);
    }
    MembershipFloorFiles(Path parent,MembershipRoot root,MembershipIdentity local,MembershipResources resources,
            MembershipCurrentGeneration.Verifier verifier,boolean releaseEnabled) throws IOException {
        this(parent,root,local,resources,Objects.requireNonNull(verifier),null,releaseEnabled);
    }
    MembershipFloorFiles(Path parent,MembershipRoot root,MembershipIdentity local,MembershipResources resources,
            MembershipGrantJournal.HistoryRead owner,boolean releaseEnabled)throws IOException {
        this(parent,root,local,resources,null,Objects.requireNonNull(owner),releaseEnabled);
    }
    private MembershipFloorFiles(Path parent,MembershipRoot root,MembershipIdentity local,MembershipResources resources,
            MembershipCurrentGeneration.Verifier verifier,MembershipGrantJournal.HistoryRead owner,boolean releaseEnabled)throws IOException {
        this(parent,root,local,resources,verifier,owner,releaseEnabled,null);
    }
    MembershipFloorFiles(Path parent,MembershipRoot root,MembershipIdentity local,MembershipResources resources,
            MembershipCurrentGeneration.Verifier verifier,MembershipGrantJournal.HistoryRead owner,boolean releaseEnabled,
            MembershipCurrentGeneration selected)throws IOException {
        this.parent=parent;path=parent.resolve(DIRECTORY);this.root=root;this.local=local;this.resources=resources;this.verifier=verifier;this.historyOwner=owner;this.releaseEnabled=releaseEnabled;
        if(Files.exists(path.resolve(LOCAL),LinkOption.NOFOLLOW_LINKS))pinned=Objects.requireNonNull(selected,"local floor requires original current owner");
        if(owner!=null){owner.check();require(parent.equals(owner.directory()) && root.equals(owner.root()) && local.equals(owner.identity()),"floor history owner binding");}
        try{capture();reserve(null);if(!releasing() && complete()) {
            read();
            for(String name:files.keySet())if(!name.equals(FLOOR))force(path.resolve(name));
            for(String name:directories.keySet())AdmissionPaths.forceDirectory(path.resolve(name));
            AdmissionPaths.forceDirectory(path);force(path.resolve(FLOOR));AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);check();
        }}catch(IOException | RuntimeException | Error error){close();throw error;}
    }
    boolean pending() throws IOException{return exists && (releasing() || !complete());}
    boolean releasing(){return files.containsKey(RELEASE);}
    boolean exists(){return exists;}
    private static long limit(String name) {
        if(name.equals(LOCAL))return 4096;
        if(name.equals(RELEASE))return 65536;
        if(Set.of(PROPOSAL,FLOOR).contains(name))return 16384;
        String[] parts=name.split("/",-1);require(parts.length==2 && parts[0].matches("[0-9a-f]{64}"),"floor retained path");
        return MembershipGenerationFiles.limit(parts[1]);
    }
    private void capture() throws IOException {
        files.clear();directories.clear();exists=Files.exists(path,LinkOption.NOFOLLOW_LINKS);pathKey=exists?key(path):null;if(!exists)return;
        long total=0;
        for(String name:children(path,9)) {
            Path member=path.resolve(name);
            if(Set.of(PROPOSAL,FLOOR,LOCAL).contains(name) || releaseEnabled && name.equals(RELEASE))captureFile(name);
            else {
                require(name.matches("[0-9a-f]{64}") && directories.size()<6,"floor copy directory count/name");directories.put(name,key(member));long metadata=0;
                for(String file:children(member,32)) {
                    var captured=captureFile(name+"/"+file);
                    if(!file.endsWith(".image")){metadata=Math.addExact(metadata,captured.bytes());require(metadata<=MembershipResources.Unit.SOURCE.bytes,"floor retained metadata capacity");}
                }
                total=Math.addExact(total,metadata);
            }
        }
        require(total<=6*MembershipResources.Unit.SOURCE.bytes,"floor retained total capacity");
    }
    private void createCopyDirectory(String id)throws IOException {
        require(directories.size()<6,"floor copy directory count/name");
        Path created=Files.createDirectory(path.resolve(id));
        directories.put(id,key(created));
        check();
    }
    private FileIdentity captureFile(String name) throws IOException {
        byte[] bytes=AdmissionPaths.read(path.resolve(name),Math.toIntExact(limit(name)));var identity=inspect(path.resolve(name),bytes.length,hash(bytes));files.put(name,identity);return identity;
    }
    void check() throws IOException {checkAfterCurrent(null);}
    // The journal calls this after checking the current generation under its
    // writer monitor. A different pinned generation still needs its own check.
    void checkAfterCurrent(MembershipCurrentGeneration checkedCurrent) throws IOException {
        if(pinned!=null && pinned!=checkedCurrent)pinned.check();
        require(exists==Files.exists(path,LinkOption.NOFOLLOW_LINKS),"floor directory changed");if(!exists)return;
        var expected=new TreeSet<>(directories.keySet());for(String name:List.of(PROPOSAL,FLOOR,RELEASE,LOCAL))if(files.containsKey(name))expected.add(name);
        require(pathKey.equals(key(path)) && children(path,9).equals(expected),"floor inventory changed");
        for(var directory:directories.entrySet()) {
            String prefix=directory.getKey()+"/";var names=new TreeSet<String>();long metadata=0;
            for(var file:files.entrySet())if(file.getKey().startsWith(prefix)) {
                names.add(file.getKey().substring(prefix.length()));
                if(!file.getKey().endsWith(".image"))metadata=Math.addExact(metadata,file.getValue().bytes());
            }
            require(metadata<=MembershipResources.Unit.SOURCE.bytes,"floor retained metadata capacity");
            require(directory.getValue().equals(key(path.resolve(directory.getKey()))) && children(path.resolve(directory.getKey()),32).equals(names),"floor source directory changed");
        }
        MembershipImageChecks.verify(checks -> {
            for (var file : files.entrySet()) checks.check(path.resolve(file.getKey()), file.getValue(), "floor file inode changed");
        });
        if(files.containsKey(LOCAL)) {
            require(pinned!=null && prefix(AdmissionPaths.read(path.resolve(LOCAL),4096),pinned.selector.bytes()),"floor local selector changed");
            require(!directories.containsKey(pinned.manifest.digest()),"floor local original cannot mix with copied directory");
            if(complete())require(Arrays.equals(AdmissionPaths.read(path.resolve(LOCAL),4096),pinned.selector.bytes()),"complete floor local selector missing bytes");
        }
    }
    private MembershipGenerationFiles.Guard withFloor(MembershipGenerationFiles.Guard owner) {
        return ()->{check();owner.check();};
    }
    boolean pinsCurrent(){return pinned!=null || files.containsKey(LOCAL);}
    private boolean localCopy(String digest){return pinned!=null && pinned.manifest.digest().equals(digest);}
    private void checkPinnedCopy(MembershipFloor.Copy copy)throws IOException {
        require(pinned!=null && copy.owner.equals(local) && copy.generation.digest().equals(pinned.manifest.digest()),"floor pinned original binding");
        var original=pinned.copyFiles();var offered=copy.copyFiles();
        require(original.keySet().equals(offered.keySet()) && original.entrySet().stream().allMatch(e->Arrays.equals(e.getValue(),offered.get(e.getKey()))),"floor pinned original bytes changed");
    }
    private void reserve(SortedMap<String,byte[]> plan) {
        if(!exists && plan==null)return;
        Set<String> ids=new TreeSet<>();if(plan==null)ids.addAll(directories.keySet());else for(String name:plan.keySet())if(name.contains("/"))ids.add(name.substring(0,name.indexOf('/')));
        var required=new LinkedHashMap<String,MembershipResources.StorageReservation>();
        for(String id:ids)required.putAll(copyReservations(plan,id));
        require(required.keySet().containsAll(copyLeases.keySet()),"floor reservation cannot drop original parts");
        reserveParts(required);reserved=plan==null?null:hash(plan.get(PROPOSAL));
    }
    private void reserveParts(Map<String,MembershipResources.StorageReservation> required) {
        var growth=new LinkedHashMap<MembershipResources.Lease,Long>();var additions=new ArrayList<MembershipResources.StorageReservation>();
        var names=new ArrayList<String>();
        required.forEach((name,row)->{var lease=copyLeases.get(name);
            if(lease==null){names.add(name);additions.add(row);}else growth.put(lease,row.bytes());});
        var acquired=resources.extendSources(growth,additions);
        for(int n=0;n<names.size();n++){var lease=acquired.get(n);copyLeases.put(names.get(n),lease);leases.add(lease);}
    }
    private void reserveCopy(SortedMap<String,byte[]> plan,String id) {
        reserveParts(copyReservations(plan,id));
    }
    private Map<String,MembershipResources.StorageReservation> copyReservations(SortedMap<String,byte[]> plan,String id) {
        long metadata=0;var images=new TreeMap<String,Long>();String prefix=id+"/";
        if(plan==null)for(var file:files.entrySet())if(file.getKey().startsWith(prefix)) {
            if(file.getKey().endsWith(".image"))images.put(file.getKey(),file.getValue().bytes());else metadata=Math.addExact(metadata,file.getValue().bytes());
        }
        if(plan!=null)for(var file:plan.entrySet())if(file.getKey().startsWith(prefix)) {
            if(file.getKey().endsWith(".image"))images.put(file.getKey(),(long)file.getValue().length);else metadata=Math.addExact(metadata,file.getValue().length);
        }
        var required=new LinkedHashMap<String,MembershipResources.StorageReservation>();
        required.put(id,new MembershipResources.StorageReservation(MembershipResources.Unit.SOURCE,"floor:"+id,Math.max(1,metadata)));
        int ordinal=0;for(var image:images.entrySet())required.put(image.getKey(),new MembershipResources.StorageReservation(
                MembershipResources.Unit.APPLICATION,"floor:"+id+":"+(ordinal++),Math.max(1,image.getValue())));
        return required;
    }
    private boolean complete() throws IOException {
        if(!files.containsKey(FLOOR))return false;
        require(files.containsKey(PROPOSAL),"floor has no original proposal");
        byte[] proposed=AdmissionPaths.read(path.resolve(PROPOSAL),16384),actual=AdmissionPaths.read(path.resolve(FLOOR),16384);
        require(prefix(actual,proposed),"floor differs from original proposal");
        return actual.length==proposed.length && actual.length>0;
    }
    private Decoded bound(byte[] bytes) {
        var floor=decode(bytes,"records","FLOOR");require(floor.value().get("root").equals(root.manifestDigest()) && floor.value().get("node").equals(local.nodeId().value()),"retained floor root/owner");return floor;
    }
    record Retained(Decoded floor,List<MembershipFloor.Copy> copies) {}
    /** A complete proposal is only a recovery locator. It does not attest to
     * remote force observations and cannot authorize retirement or a grant. */
    Optional<Decoded> pendingProposal(MembershipFloor.Copy current)throws IOException {
        check();if(!pending())return Optional.empty();
        // Before any proposal or remote copy exists, no quorum has been fixed.
        // A partial local-selector pin still binds only the unchanged local
        // generation and cannot attest to a floor or permit deletion.
        if(!releasing() && !files.containsKey(PROPOSAL) && directories.isEmpty()
                && (files.isEmpty() || files.keySet().equals(Set.of(LOCAL))))return Optional.empty();
        require(!releasing() && files.containsKey(PROPOSAL),"partial floor requires original complete proposal");
        var proposal=bound(AdmissionPaths.read(path.resolve(PROPOSAL),16384));
        require(proposal.value().get("cut").equals(current.capsule.context.cut),"partial floor local cut changed");
        var refs=list(proposal.value().get("sources")).stream().map(MembershipFormat::object).toList();
        require(refs.stream().anyMatch(current.reference()::equals),"partial floor local generation changed");
        var ids=new TreeSet<String>();for(var ref:refs)ids.add((String)ref.get("generation"));
        require(ids.containsAll(directories.keySet()),"unrelated retained floor directory");
        if(files.containsKey(FLOOR))require(prefix(AdmissionPaths.read(path.resolve(FLOOR),16384),proposal.bytes()),"floor differs from original proposal");
        check();return Optional.of(proposal);
    }
    /** Borrow complete retained bytes without remembering a remote force. The
     * caller must authenticate them again through the permanent remote owner. */
    Optional<PendingPrefix> pendingPrefix(MembershipFloor.Copy current,Map<String,Object> reference,
            MembershipGenerationFiles.Guard owner)throws IOException {
        owner.check();var proposal=pendingProposal(current).orElseThrow();
        require(list(proposal.value().get("sources")).contains(reference),"pending prefix original proposal reference");
        String id=(String)reference.get("generation"),prefix=id+"/";
        if(!files.containsKey(prefix+"generation.gsr"))return Optional.empty();
        Decoded generation;
        try{generation=decode(AdmissionPaths.read(path.resolve(prefix+"generation.gsr"),65536),"records","GENERATION");}
        catch(IllegalArgumentException incomplete) {
            // An unusable locator cannot authenticate a borrow. Preserve the
            // ordinary full-receive path: its fresh original must still match
            // every retained prefix before anything can be resumed or forced.
            return Optional.empty();
        }
        require(generation.digest().equals(id) && generation.value().get("node").equals(reference.get("voter"))
                && generation.value().get("root").equals(root.manifestDigest())
                && generation.value().get("catalog").equals(reference.get("catalog"))
                && generation.value().get("application").equals(reference.get("snapshot")),"pending prefix original generation");
        var expected=new TreeSet<String>(Set.of("generation.gsr"));var members=new TreeMap<String,byte[]>();
        members.put("generation.gsr",generation.bytes());long metadata=generation.size();
        for(Object value:list(generation.value().get("files"))) {
            var row=object(value);String name=(String)row.get("path");long length=number(row.get("size"));
            require(expected.add(name) && length>0 && length<=MembershipGenerationFiles.limit(name),"pending prefix member extent");
            if(!name.endsWith(".image")){metadata=Math.addExact(metadata,length);require(metadata<=MembershipResources.Unit.SOURCE.bytes,"pending prefix metadata capacity");}
            var actual=files.get(prefix+name);if(actual==null || actual.bytes()<length)return Optional.empty();
            require(actual.bytes()==length && actual.digest().equals(row.get("sha256")),"pending prefix member changed");
            members.put(name,AdmissionPaths.read(path.resolve(prefix+name),Math.toIntExact(length)));
        }
        var actualNames=new TreeSet<String>();for(String name:files.keySet())if(name.startsWith(prefix))actualNames.add(name.substring(prefix.length()));
        require(expected.equals(actualNames) && members.containsKey(PACKET),"pending prefix complete inventory");
        var packet=MembershipSourcePacket.decode(members.get(PACKET));
        require(packet.capsule().digest().equals(generation.value().get("capsule"))
                && packet.capsule().value().get("cut").equals(generation.value().get("cut")),"pending prefix original packet");
        var images=new TreeMap<String,byte[]>();for(String hash:packet.images().keySet())images.put(hash,members.get(hash+".image"));packet.verifyImages(images);
        var pinned=new TreeMap<String,FileIdentity>();for(String name:expected)pinned.put(prefix+name,files.get(prefix+name));
        var result=new PendingPrefix(current,proposal,current.capsule.context.identities.get(reference.get("voter")),packet,images,pinned,owner);
        result.check();return Optional.of(result);
    }
    final class PendingPrefix implements AutoCloseable {
        private final MembershipFloor.Copy current;
        private final Decoded proposal;
        final MembershipIdentity identity;
        private final MembershipSourcePacket packet;
        private final Map<String,byte[]> images;
        private final Map<String,FileIdentity> pinned;
        private final MembershipGenerationFiles.Guard owner;
        private volatile boolean closed;
        private PendingPrefix(MembershipFloor.Copy current,Decoded proposal,MembershipIdentity identity,MembershipSourcePacket packet,
                Map<String,byte[]> images,Map<String,FileIdentity> pinned,MembershipGenerationFiles.Guard owner) {
            this.current=current;this.proposal=proposal;this.identity=Objects.requireNonNull(identity);this.packet=packet;
            this.images=Map.copyOf(images);this.pinned=Map.copyOf(pinned);this.owner=owner;
        }
        void check()throws IOException {
            require(!closed,"pending prefix borrow closed");owner.check();MembershipFloorFiles.this.check();
            require(pendingProposal(current).map(v->Arrays.equals(v.bytes(),proposal.bytes())).orElse(false),"pending prefix authority changed");
            for(var item:pinned.entrySet())require(item.getValue().equals(files.get(item.getKey())),"pending prefix physical copy changed");
            owner.check();require(!closed,"pending prefix borrow closed");
        }
        MembershipSourcePacket packet()throws IOException {check();return packet;}
        MembershipResources resources(){return resources;}
        MembershipIdentity local(){return local;}
        Map<String,byte[]> images()throws IOException {check();var copy=new TreeMap<String,byte[]>();images.forEach((k,v)->copy.put(k,v.clone()));check();return copy;}
        @Override public void close(){closed=true;}
    }
    /** Resume one freshly authenticated original, retaining all old charges.
     * The caller may drain its receiver only after this method forces the copy
     * and both parents. Authority still requires establish with every original. */
    void resumeCopy(MembershipFloor.Copy current,Decoded proposal,MembershipFloor.Copy copy,
            MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut)throws IOException {
        owner.check();var original=pendingProposal(current).orElseThrow();
        require(Arrays.equals(original.bytes(),proposal.bytes()),"floor requires exact original proposal");
        MembershipFloor.covers(current.capsule,copy);
        require(list(original.value().get("sources")).contains(copy.reference()),"partial floor requires exact original copy");
        String id=copy.generation.digest();
        if(localCopy(id)){checkPinnedCopy(copy);pinned.sealFloorOriginal();owner.check();return;}
        var plan=new TreeMap<String,byte[]>();
        for(var file:copy.copyFiles().entrySet())plan.put(id+"/"+file.getKey(),file.getValue());
        for(var file:files.entrySet())if(file.getKey().startsWith(id+"/"))
            require(plan.containsKey(file.getKey()) && prefix(AdmissionPaths.read(path.resolve(file.getKey()),Math.toIntExact(limit(file.getKey()))),plan.get(file.getKey())),
                    "partial floor original copy changed");
        reserveCopy(plan,id);cut.at("FLOOR_RESUME_RESERVED");check();owner.check();
        var checked=withFloor(owner);
        completeFile(PROPOSAL,proposal.bytes(),checked,cut,"FLOOR_PROPOSAL");
        if(!directories.containsKey(id))createCopyDirectory(id);
        cut.at("FLOOR_COPY_CREATED");check();owner.check();
        completeFile(id+"/generation.gsr",plan.get(id+"/generation.gsr"),checked,cut,"FLOOR_MANIFEST");
        for(var file:plan.entrySet())if(!file.getKey().endsWith("/generation.gsr"))
            completeFile(file.getKey(),file.getValue(),checked,cut,file.getKey().endsWith(".image")?"FLOOR_IMAGE":"FLOOR_MEMBER");
        AdmissionPaths.forceDirectory(path.resolve(id));cut.at("FLOOR_COPY_DIRECTORY_FORCED");check();owner.check();
        AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);
        cut.at("FLOOR_RESUME_COPY_FORCED");check();owner.check();
    }
    Optional<Decoded> read() throws IOException {return retained().map(Retained::floor);}
    Optional<Retained> retained() throws IOException {
        if(releasing()){check();return Optional.empty();}
        return retainedOriginal();
    }
    private Optional<Retained> retainedOriginal() throws IOException {
        check();if(!complete())return Optional.empty();
        OriginalRead read=null;
        // Only native history under its journal monitor can share these physical
        // checks during this private read-only decode. Constructors and the
        // caller-supplied verifier keep their original per-callback checks.
        if(historyOwner!=null && historyOwner.serialized()){historyOwner.check();read=new OriginalRead();}
        try{return retainedOriginal(read);}finally{if(read!=null)read.active=false;}
    }
    private final class OriginalRead {
        private final Thread thread=Thread.currentThread();
        private boolean active=true;
        private void check(MembershipFloorFiles source) {
            require(active && source==MembershipFloorFiles.this && thread==Thread.currentThread()
                    && historyOwner!=null && historyOwner.serialized(),"floor original read expired/unserialized");
        }
    }
    private Optional<Retained> retainedOriginal(OriginalRead read) throws IOException {
        var floor=bound(AdmissionPaths.read(path.resolve(FLOOR),16384));
        var copies=new ArrayList<MembershipFloor.Copy>();var expected=new TreeSet<String>(Set.of(PROPOSAL,FLOOR));if(releasing())expected.add(RELEASE);if(files.containsKey(LOCAL))expected.add(LOCAL);
        var rootBytes=decode(AdmissionPaths.read(parent.resolve("root.gsr"),16384),"records","ROOT");MembershipFloor.Copy own=null;
        for(Object row:list(floor.value().get("sources"))) {
            var ref=object(row);String id=(String)ref.get("generation");String prefix=id+"/";var members=new TreeMap<String,byte[]>();
            if(localCopy(id)) {
                require(files.containsKey(LOCAL) && ref.get("voter").equals(local.nodeId().value()),"floor pinned voter mismatch");
                members.putAll(pinned.copyFiles());
            }
            for(String name:files.keySet())if(name.startsWith(prefix)){expected.add(name);members.put(name.substring(prefix.length()),AdmissionPaths.read(path.resolve(name),Math.toIntExact(limit(name))));}
            require(members.containsKey("generation.gsr") && members.containsKey(PACKET),"retained floor copy absent");
            var generation=decode(members.get("generation.gsr"),"records","GENERATION");require(generation.digest().equals(id),"retained floor generation digest");
            var packet=MembershipSourcePacket.decode(members.get(PACKET));var images=new TreeMap<String,byte[]>();packet.images().keySet().forEach(h->images.put(h,members.get(h+".image")));
            MembershipCapsule capsule;
            if(historyOwner==null)capsule=Objects.requireNonNull(verifier.verify(rootBytes,packet,images));
            else {
                var retained=new RetainedCopy(this,floor,generation,ref,packet,members,read);
                try{capsule=MembershipCapsule.verifyStored(rootBytes,packet,images,retained);}finally{retained.active=false;}
            }
            require(Arrays.equals(capsule.packet.bytes(),packet.bytes()),"floor verifier substituted source");
            String voter=(String)ref.get("voter");var owner=capsule.context.identities.get(voter);require(owner!=null,"retained floor unknown identity");
            // The forced FLOOR remembers the admitted copy observation. Reopen checks its
            // original full bytes, never invents a new remote ACK or eligible vote.
            var remembered=new Owned(voter,owner.storageId(),id,cutDigest(capsule.context.cut));
            var copy=MembershipFloor.Copy.verify(generation,capsule,owner,Set.of(remembered),members);
            require(copy.reference().equals(ref),"retained floor source binding");copies.add(copy);if(voter.equals(local.nodeId().value()))own=copy;
        }
        require(expected.equals(files.keySet()) && directories.size()+(files.containsKey(LOCAL)?1:0)==copies.size() && own!=null
                && (!files.containsKey(LOCAL) || localCopy(own.generation.digest())),"retained floor inventory/owner");
        MembershipFloor.verify(floor,root,own,copies);check();
        if(read!=null){read.check(this);historyOwner.check();}
        return Optional.of(new Retained(floor,List.copyOf(copies)));
    }
    static final class RetainedCopy implements MembershipCapsule.StoredCopy {
        private final MembershipFloorFiles source;
        private final Decoded floor,generation;
        private final Map<String,Object> reference;
        private final MembershipSourcePacket packet;
        private final Map<String,byte[]> members;
        private final OriginalRead read;
        private boolean active=true;
        private RetainedCopy(MembershipFloorFiles source,Decoded floor,Decoded generation,Map<String,Object> reference,
                MembershipSourcePacket packet,Map<String,byte[]> members,OriginalRead read) {
            this.source=source;this.floor=floor;this.generation=generation;this.reference=reference;this.packet=packet;this.members=Map.copyOf(members);this.read=read;
        }
        public void check(Decoded root,MembershipSourcePacket packet)throws IOException {
            require(active && source.historyOwner!=null,"floor history read expired");
            if(read==null){source.historyOwner.check();source.check();}else read.check(source);
            require(source.complete() && Arrays.equals(floor.bytes(),AdmissionPaths.read(source.path.resolve(FLOOR),16384))
                    && root.rootDigest().equals(source.root.manifestDigest()) && Arrays.equals(this.packet.bytes(),packet.bytes())
                    && list(floor.value().get("sources")).contains(reference) && generation.digest().equals(reference.get("generation")),"floor history original binding");
        }
        public byte[] ancestry(){require(active,"floor history read expired");return members.getOrDefault("ancestry.gsr",new byte[0]).clone();}
        public Optional<byte[]> coverage(){require(active,"floor history read expired");return Optional.ofNullable(members.get(MembershipSelectionCoverage.FILE)).map(byte[]::clone);}
        public Decoded record(String name,String kind) {
            require(active && Set.of("promise.gsr","selected.gsr").contains(name) && members.containsKey(name),"floor history record scope");return decode(members.get(name),"records",kind);
        }
    }
    Decoded establish(MembershipFloor.Copy current,List<MembershipFloor.Copy> offered,
            MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut) throws IOException {
        return establish(current,offered,owner,cut,null);
    }
    /** Receiving scratch may leave only after its exact complete replacement is
     * forced. The FLOOR authority is still written last, after every copy. */
    Decoded establish(MembershipFloor.Copy current,List<MembershipFloor.Copy> offered,
            MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut,Handoff handoff)throws IOException {
        return establishChecked(current,offered,withFloor(owner),cut,handoff);
    }
    private Decoded establishChecked(MembershipFloor.Copy current,List<MembershipFloor.Copy> offered,
            MembershipGenerationFiles.Guard checked,MembershipBallotAllocator.Cut cut,Handoff handoff)throws IOException {
        require(!releasing(),"pending floor release must finish before new floor");var floor=MembershipFloor.create(root,current,offered);require(current.owner.equals(local),"floor publication owner");
        var plan=new TreeMap<String,byte[]>();plan.put(PROPOSAL,floor.bytes());plan.put(FLOOR,floor.bytes());
        if(pinned!=null){checkPinnedCopy(current);plan.put(LOCAL,pinned.selector.bytes());}
        for(var copy:offered)if(!localCopy(copy.generation.digest()))for(var file:copy.copyFiles().entrySet())plan.put(copy.generation.digest()+"/"+file.getKey(),file.getValue());
        checked.check();require(plan.keySet().containsAll(files.keySet()),"unrelated retained floor files");
        for(var file:files.entrySet())require(prefix(AdmissionPaths.read(path.resolve(file.getKey()),Math.toIntExact(limit(file.getKey()))),plan.get(file.getKey())),"floor requires exact original proposal");
        var ids=new TreeSet<String>();for(var copy:offered)if(!localCopy(copy.generation.digest()))ids.add(copy.generation.digest());require(ids.containsAll(directories.keySet()),"unrelated retained floor directory");
        var ordered=new ArrayList<>(ids);
        if(handoff==null) {if(!floor.digest().equals(reserved))reserve(plan);}
        else {
            // All existing physical copies stay charged, including partial files
            // reopened after interruption. Receive replacements before the local
            // duplicate so each completed replacement releases one scratch slot.
            for(String id:directories.keySet())reserveCopy(plan,id);
            ordered.sort(Comparator.comparing((String id)->id.equals(current.generation.digest())).thenComparing(id->id));
            reserveCopy(plan,ordered.getFirst());reserved=floor.digest();
        }
        cut.at("FLOOR_RESERVED");checked.check();
        if(!exists){Files.createDirectory(path);pathKey=key(path);exists=true;check();}cut.at("FLOOR_DIRECTORY_CREATED");checked.check();
        if(pinned!=null) {
            pinned.sealFloorOriginal();cut.at("FLOOR_LOCAL_ORIGINAL_FORCED");checked.check();
            completeFile(LOCAL,plan.get(LOCAL),checked,cut,"FLOOR_LOCAL_SELECTOR");
            AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);cut.at("FLOOR_LOCAL_PARENT_FORCED");checked.check();
        }
        completeFile(PROPOSAL,plan.get(PROPOSAL),checked,cut,"FLOOR_PROPOSAL");
        for(String id:ordered) {
            if(handoff!=null)reserveCopy(plan,id);
            if(!directories.containsKey(id))createCopyDirectory(id);cut.at("FLOOR_COPY_CREATED");checked.check();
            completeFile(id+"/generation.gsr",plan.get(id+"/generation.gsr"),checked,cut,"FLOOR_MANIFEST");
            for(var file:plan.entrySet())if(file.getKey().startsWith(id+"/") && !file.getKey().endsWith("/generation.gsr"))
                completeFile(file.getKey(),file.getValue(),checked,cut,file.getKey().endsWith(".image")?"FLOOR_IMAGE":"FLOOR_MEMBER");
            AdmissionPaths.forceDirectory(path.resolve(id));cut.at("FLOOR_COPY_DIRECTORY_FORCED");checked.check();
            if(handoff!=null) {
                AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);checked.check();
                handoff.forced(offered.stream().filter(copy->copy.generation.digest().equals(id)).findFirst().orElseThrow());
                cut.at("FLOOR_COPY_HANDED_OFF");checked.check();
            }
        }
        AdmissionPaths.forceDirectory(path);cut.at("FLOOR_COPIES_FORCED");checked.check();
        completeFile(FLOOR,plan.get(FLOOR),checked,cut,"FLOOR_AUTHORITY");
        AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);cut.at("FLOOR_PARENT_FORCED");checked.check();
        var retained=read().orElseThrow();require(Arrays.equals(retained.bytes(),floor.bytes()),"floor publication bytes changed");cut.at("FLOOR_BEFORE_RETURN");checked.check();return floor;
    }
    /** The complete selected local original remains owned/charged in generations.
     * Its selector may not change until this floor has been fully released. */
    Decoded establishPinned(MembershipCurrentGeneration selected,MembershipFloor.Copy current,List<MembershipFloor.Copy> offered,
            MembershipGrantJournal journal,MembershipBallotAllocator.Cut cut,Handoff handoff)throws IOException {
        require(pinned==null || pinned==selected,"floor pinned owner changed");
        require(!exists || files.containsKey(LOCAL) || files.isEmpty() && directories.isEmpty(),"existing copied floor cannot change representation");
        selected.check();pinned=selected;checkPinnedCopy(current);
        return establishChecked(current,offered,()->journal.checkPinnedFloor(this,selected),cut,handoff);
    }
    /** Re-seal the complete already owned floor before a retirement borrows its exact images. */
    void resealForRetirement(MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut)throws IOException {
        retained().orElseThrow(()->new IllegalArgumentException("retirement requires complete unreleased floor"));owner.check();
        if(pinned!=null)pinned.sealFloorOriginal();
        for(String name:files.keySet())if(!name.equals(FLOOR)) {check();owner.check();force(path.resolve(name));}
        for(String name:directories.keySet())AdmissionPaths.forceDirectory(path.resolve(name));
        AdmissionPaths.forceDirectory(path);force(path.resolve(FLOOR));AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);
        cut.at("RETIREMENT_BORROWED_IMAGES_FORCED");check();owner.check();
    }
    /** Exact cleanup authority; never reconstruct a floor from partially deleted copies. */
    private Decoded releasePlan(MembershipCurrentGeneration current,Retained retained,MembershipPendingAccept.Vote successor) throws IOException {
        current.check();var own=retained.copies().stream().filter(c->c.owner.equals(local)).findFirst().orElseThrow();
        current.verifyParents(List.of(own.capsule.terminal()));
        if(own.generation.value().get("ownedTail")!=null) {
            var accept=decode(own.fileBytes("owned-tail.gsr"),"records","ACCEPT");
            if(number(accept.value().get("index"))>number(object(retained.floor().value().get("cut")).get("index"))) {
                var entry=decode(own.capsule.packet.objectBytes((String)accept.value().get("entry")),"records","ENTRY");
                for(String digest:List.of(accept.digest(),entry.digest(),(String)entry.value().get("payload")))
                    require(Arrays.equals(own.capsule.packet.objectBytes(digest),current.capsule.packet.objectBytes(digest)),"floor release loses original above-floor bytes");
                if(number(accept.value().get("index"))>number(current.capsule.context.cut.get("index")))
                    require(accept.digest().equals(current.manifest.value().get("ownedTail")) || MembershipContextTail.successor(current,accept,successor),"floor release loses unresolved ownership");
            }
        }
        var inventory=new ArrayList<Map<String,Object>>();
        for(var file:files.entrySet())if(!file.getKey().equals(RELEASE))inventory.add(Map.of("path",DIRECTORY+"/"+file.getKey(),"size",file.getValue().bytes(),"sha256",file.getValue().digest()));
        return decode(encode("records","RETIREMENT",Map.of("root",root.manifestDigest(),"node",local.nodeId().value(),
                "floor",retained.floor().digest(),"selector",current.selector.digest(),"files",inventory)),"records","RETIREMENT");
    }
    private void validateRelease(Decoded record,MembershipCurrentGeneration current) throws IOException {
        check();current.check();var value=record.value();
        require(value.get("root").equals(root.manifestDigest()) && value.get("node").equals(local.nodeId().value())
                && value.get("selector").equals(current.selector.digest()),"floor release authority context changed");
        var expected=new TreeMap<String,Map<String,Object>>();var ids=new TreeSet<String>();String previous=null;long metadata=0;int images=0;
        for(Object row:list(value.get("files"))) {
            var file=object(row);String full=(String)file.get("path");
            require(full.startsWith(DIRECTORY+"/") && (previous==null || previous.compareTo(full)<0),"floor release inventory path/order");previous=full;
            String name=full.substring(DIRECTORY.length()+1);require(!name.equals(RELEASE),"floor release cannot list itself");
            long size=number(file.get("size"));require(size>0 && size<=limit(name),"floor release inventory capacity");expected.put(name,file);
            if(name.contains("/"))ids.add(name.substring(0,name.indexOf('/')));
            if(name.endsWith(".image")){images++;require(name.endsWith("/"+file.get("sha256")+".image"),"floor release image binding");}
            else metadata=Math.addExact(metadata,size);
        }
        require(expected.containsKey(FLOOR) && expected.containsKey(PROPOSAL) && ids.size()>=2 && ids.size()<=6
                && images<=7 && metadata<=6*MembershipResources.Unit.SOURCE.bytes+32768,"floor release complete inventory");
        require(expected.get(FLOOR).get("sha256").equals(value.get("floor")) && expected.get(PROPOSAL).equals(Map.of("path",DIRECTORY+"/"+PROPOSAL,
                "size",expected.get(FLOOR).get("size"),"sha256",value.get("floor"))),"floor release original authority binding");
        for(String id:ids)require(expected.containsKey(id+"/generation.gsr") && expected.containsKey(id+"/source.gscp") && expected.containsKey(id+"/promise.gsr"),"floor release complete source inventory");
        if(expected.containsKey(LOCAL))require(expected.get(LOCAL).get("sha256").equals(current.selector.digest())
                && number(expected.get(LOCAL).get("size"))==current.selector.bytes().length,"floor release pinned selector binding");
        require(ids.containsAll(directories.keySet()),"floor release unlisted directory");
        for(var file:files.entrySet())if(!file.getKey().equals(RELEASE)) {
            var wanted=expected.get(file.getKey());require(wanted!=null && number(wanted.get("size"))==file.getValue().bytes()
                    && wanted.get("sha256").equals(file.getValue().digest()),"floor release remaining bytes changed");
        }
        if(releasing())require(prefix(AdmissionPaths.read(path.resolve(RELEASE),65536),record.bytes()),"floor release requires exact original decision");
    }
    /** Read-only preflight for a transition which must finish by releasing this floor. */
    void checkRelease(MembershipCurrentGeneration current)throws IOException {checkRelease(current,null);}
    void checkRelease(MembershipCurrentGeneration current,MembershipPendingAccept.Vote successor)throws IOException {
        require(releaseEnabled && !releasing(),"complete unreleased floor required");check();
        var retained=retainedOriginal().orElseThrow(()->new IllegalArgumentException("complete floor required before release"));
        validateRelease(releasePlan(current,retained,successor),current);
    }
    void release(MembershipCurrentGeneration current,MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut) throws IOException {
        release(current,null,owner,cut);
    }
    void release(MembershipCurrentGeneration current,MembershipPendingAccept.Vote successor,MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut) throws IOException {
        require(releaseEnabled,"floor release owner required");check();owner.check();if(!exists)return;
        if(files.isEmpty() && directories.isEmpty()){clearReleased(owner,cut);return;}
        Decoded record;
        if(files.containsKey(FLOOR)) {
            var retained=retainedOriginal().orElseThrow(()->new IllegalArgumentException("complete floor required before release"));record=releasePlan(current,retained,successor);
        }else {
            require(releasing(),"incomplete floor cannot be released");record=decode(AdmissionPaths.read(path.resolve(RELEASE),65536),"records","RETIREMENT");
        }
        validateRelease(record,current);owner.check();
        // Also reseal an existing complete authority before resuming any deletion.
        completeFile(RELEASE,record.bytes(),withFloor(owner),cut,"FLOOR_RELEASE_AUTHORITY");
        AdmissionPaths.forceDirectory(path);AdmissionPaths.forceDirectory(parent);cut.at("FLOOR_RELEASE_PARENT_FORCED");validateRelease(record,current);owner.check();
        if(files.containsKey(FLOOR))deleteReleased(FLOOR,record,current,owner,cut,"FLOOR_RELEASE_RELINQUISHED");
        for(String name:new TreeSet<>(files.keySet()))if(name.contains("/"))deleteReleased(name,record,current,owner,cut,"FLOOR_RELEASE_FILE_DELETED");
        for(String name:new TreeSet<>(directories.keySet())) {
            validateRelease(record,current);owner.check();require(children(path.resolve(name),32).isEmpty(),"floor release source not empty");
            Files.delete(path.resolve(name));directories.remove(name);check();AdmissionPaths.forceDirectory(path);cut.at("FLOOR_RELEASE_COPY_DELETED");validateRelease(record,current);owner.check();
        }
        if(files.containsKey(PROPOSAL))deleteReleased(PROPOSAL,record,current,owner,cut,"FLOOR_RELEASE_PROPOSAL_CLEARED");
        if(files.containsKey(LOCAL))deleteReleased(LOCAL,record,current,owner,cut,"FLOOR_RELEASE_LOCAL_CLEARED");
        require(files.keySet().equals(Set.of(RELEASE)) && directories.isEmpty(),"floor release authority must clear last");
        validateRelease(record,current);owner.check();Files.delete(path.resolve(RELEASE));files.remove(RELEASE);check();AdmissionPaths.forceDirectory(path);
        cut.at("FLOOR_RELEASE_AUTHORITY_CLEARED");check();owner.check();clearReleased(owner,cut);
    }
    private void deleteReleased(String name,Decoded record,MembershipCurrentGeneration current,MembershipGenerationFiles.Guard owner,
            MembershipBallotAllocator.Cut cut,String event)throws IOException {
        validateRelease(record,current);owner.check();Files.delete(path.resolve(name));files.remove(name);check();AdmissionPaths.forceDirectory(path.resolve(name).getParent());
        cut.at(event);validateRelease(record,current);owner.check();
    }
    private void clearReleased(MembershipGenerationFiles.Guard owner,MembershipBallotAllocator.Cut cut)throws IOException {
        check();owner.check();require(files.isEmpty() && directories.isEmpty(),"floor release still owns bytes");
        Files.delete(path);exists=false;pathKey=null;check();AdmissionPaths.forceDirectory(parent);cut.at("FLOOR_RELEASE_CLEARED");check();owner.check();close();
    }

    private void completeFile(String name,byte[] bytes,MembershipGenerationFiles.Guard checked,MembershipBallotAllocator.Cut cut,String event) throws IOException {
        checked.check();Path file=path.resolve(name);
        require(bytes.length<=limit(name),"floor member size");
        var prior=files.get(name);
        if(prior!=null)require(prefix(AdmissionPaths.read(file,bytes.length),bytes),"floor member changed from exact prefix");
        try(var channel=MembershipFileAccess.open(file,prior==null?Set.of(StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS):
                Set.of(StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS))) {
            Object inode=MembershipFileAccess.key(channel);
            require(prior==null || prior.key().equals(inode),"floor member inode changed");
            if(prior==null && name.equals(RELEASE)) {
                files.put(name,new FileIdentity(inode,0,hash(new byte[0])));
                cut.at("FLOOR_RELEASE_AUTHORITY_CREATED");checked.check();
            }
            int offset=prior==null?0:Math.toIntExact(prior.bytes());
            require(channel.size()==offset,"floor member prefix length changed");
            channel.position(offset);
            var suffix=ByteBuffer.wrap(bytes,offset,bytes.length-offset);
            while(suffix.hasRemaining())require(channel.write(suffix)>0,"floor member write stalled");
            // Only this descriptor changed. Keep all other original inodes and
            // digests pinned across the callback; never adopt an unrelated file.
            var written=inspect(file,bytes.length,hash(bytes));
            require(inode.equals(written.key()),"floor member inode changed");
            files.put(name,written);
            cut.at(event+"_WRITTEN");checked.check();channel.force(true);cut.at(event+"_FORCED");checked.check();
        }
        AdmissionPaths.exact(file,bytes);
    }
    private static boolean prefix(byte[] actual,byte[] expected){return actual.length<=expected.length && Arrays.equals(actual,0,actual.length,expected,0,actual.length);}
    @Override public void close(){leases.forEach(MembershipResources.Lease::close);leases.clear();copyLeases.clear();reserved=null;pinned=null;}
}
