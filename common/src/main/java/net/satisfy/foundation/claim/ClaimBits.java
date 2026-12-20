package net.satisfy.foundation.claim;

import net.satisfy.foundation.Foundation;
import java.io.ByteArrayOutputStream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.network.FriendlyByteBuf;

public final class ClaimBits {
    private ClaimBits() {
    }

    public static void write(FriendlyByteBuf buf, byte[] bits) {
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        deflater.setInput(bits);
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        while (!deflater.finished()) {
            out.write(chunk, 0, deflater.deflate(chunk));
        }
        deflater.end();
        buf.writeByteArray(out.toByteArray());
    }

    public static byte[] read(FriendlyByteBuf buf, int size) {
        byte[] packed = buf.readByteArray(Math.max(64, size + 64));
        Inflater inflater = new Inflater();
        inflater.setInput(packed);
        byte[] bits = new byte[size];
        try {
            int read = 0;
            while (read < size && !inflater.finished()) {
                int n = inflater.inflate(bits, read, size - read);
                if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    break;
                }
                read += n;
            }
        } catch (DataFormatException exception) {
            Foundation.LOGGER.debug("Ignored broken claim cells", exception);
        } finally {
            inflater.end();
        }
        return bits;
    }
}
