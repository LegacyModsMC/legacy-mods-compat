// Stands for scala.NotImplementedError (relocated, see LegacyRelocator): Thaumcraft's OBJ MeshLoader throws it on unsupported lines.
package legacybridge.v1122.scala;

public class NotImplementedError extends Error {
    public NotImplementedError() { super("an implementation is missing"); }
}
