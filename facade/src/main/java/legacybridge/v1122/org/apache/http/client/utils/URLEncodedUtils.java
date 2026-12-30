package legacybridge.v1122.org.apache.http.client.utils;

import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import legacybridge.v1122.org.apache.http.NameValuePair;

public final class URLEncodedUtils {
    private URLEncodedUtils() {}
    /** "a=1&b" as its pairs; the value of a name without "=" is null */
    public static List<NameValuePair> parse(String query, Charset charset) {
        var out = new ArrayList<NameValuePair>();
        if (query != null) for (String part : query.split("[&;]")) {
            int eq = part.indexOf('=');
            String name = URLDecoder.decode(eq < 0 ? part : part.substring(0, eq), charset), value = eq < 0 ? null : URLDecoder.decode(part.substring(eq + 1), charset);
            if (!name.isEmpty()) out.add(new NameValuePair() {
                @Override public String getName() { return name; }
                @Override public String getValue() { return value; }
            });
        }
        return out;
    }
}
