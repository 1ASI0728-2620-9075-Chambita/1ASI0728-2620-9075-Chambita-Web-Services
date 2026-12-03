package pe.chambitalabs.platform.assistance.application.internal.prompts;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/** Masks emails, phone numbers and links written in free text before it is sent to the model. */
@Component
public class PersonalDataMasker {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern LINK = Pattern.compile("(https?://|www\\.)\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile("\\+?\\d[\\d\\s-]{6,}\\d");

    public String mask(String text) {
        if (text == null) {
            return "";
        }
        var masked = EMAIL.matcher(text).replaceAll("[correo]");
        masked = LINK.matcher(masked).replaceAll("[enlace]");
        return PHONE.matcher(masked).replaceAll("[teléfono]");
    }
}
