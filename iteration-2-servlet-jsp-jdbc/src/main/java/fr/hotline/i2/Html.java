package fr.hotline.i2;

public final class Html {

    private Html() {
    }

    /** Echappe le HTML pour eviter toute injection dans les pages JSP. */
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
