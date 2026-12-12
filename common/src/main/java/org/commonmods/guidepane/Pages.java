package org.commonmods.guidepane;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class Pages {
    private final JsonObject messages;

    Pages(Locale locale) throws IOException {
        String language = switch (locale.getLanguage()) {
            case "de" -> "de_de";
            case "ja" -> "ja_jp";
            case "pt" -> "pt_br";
            case "es" -> "es_es";
            case "zh" -> "zh_cn";
            case "fr" -> "fr_fr";
            case "vi" -> "vi_vn";
            case "ru" -> "ru_ru";
            case "ko" -> "ko_kr";
            default -> "en_us";
        };
        var stream = Pages.class.getResourceAsStream("/assets/guide_pane/lang/" + language + ".json");
        if (stream == null) throw new IOException("Missing translation for " + language);
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            messages = JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    String label(String key) {
        return messages.get("guide_pane." + key).getAsString();
    }

    static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    String render(Guide guide) {
        var html = new StringBuilder("""
                <!doctype html><html><head><meta charset="utf-8">
                <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'">
                <style>
                body { margin: 0; background: #172020; color: #f2f6f1; font: 16px sans-serif; }
                main { max-width: 660px; margin: auto; padding: 34px 7%; }
                h1 { margin: 0 0 8px; font-size: 32px; }
                p { margin: 0 0 21px; color: #b6c6bf; line-height: 1.4; }
                table { border-collapse: collapse; width: 100%; }
                th, td { padding: 18px 0; text-align: left; border-top: 1px solid #3b4946; }
                th { width: 100px; }
                kbd { display: inline-block; text-align: center; min-width: 30px; padding: 5px 8px;
                      border: 1px solid #778e84; border-bottom-width: 3px; border-radius: 4px;
                      font: bold 15px monospace; color: #d6f9e0; background: #2a3734; }
                </style></head><body><main><h1>
                """);
        html.append(escape(label(guide.id))).append("</h1><p>")
                .append(escape(label("defaults"))).append("</p><table>");
        for (var shortcut : guide.shortcuts) {
            html.append("<tr><th scope=\"row\"><kbd>").append(escape(shortcut.key()))
                    .append("</kbd></th><td>").append(escape(label(shortcut.action()))).append("</td></tr>");
        }
        return html.append("</table></main></body></html>").toString();
    }
}
