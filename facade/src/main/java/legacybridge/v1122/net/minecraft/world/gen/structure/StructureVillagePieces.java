package legacybridge.v1122.net.minecraft.world.gen.structure;

import legacybridge.facade.Stub;

public class StructureVillagePieces {
    public StructureVillagePieces() {}

    public static class PieceWeight {
        public PieceWeight(Class p0, int p1, int p2) {
            Stub.hit("StructureVillagePieces$PieceWeight.<init>(Ljava/lang/Class;II)V");
        }
        protected PieceWeight() {}
    }

    public static class Start extends StructureVillagePieces.Well {
        public Start() {}
    }

    public static abstract class Village extends StructureComponent {
        public Village() {
            Stub.hit("StructureVillagePieces$Village.<init>()V");
        }
        protected Village(StructureVillagePieces.Start p0, int p1) {
            Stub.hit("StructureVillagePieces$Village.<init>(Lnet/minecraft/world/gen/structure/StructureVillagePieces$Start;I)V");
        }
    }

    public static class Well extends StructureVillagePieces.Village {
        public Well() {}
    }
}
