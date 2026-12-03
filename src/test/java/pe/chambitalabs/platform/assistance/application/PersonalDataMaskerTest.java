package pe.chambitalabs.platform.assistance.application;

import org.junit.jupiter.api.Test;
import pe.chambitalabs.platform.assistance.application.internal.prompts.PersonalDataMasker;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalDataMaskerTest {

    private final PersonalDataMasker masker = new PersonalDataMasker();

    @Test
    void masksEmailsPhonesAndLinks() {
        var masked = masker.mask("Escríbeme a rosa.huaman@gmail.com o al 987 654 321, mira www.mitienda.pe y "
                + "https://instagram.com/rosa");
        assertThat(masked).doesNotContain("rosa.huaman", "987", "mitienda", "instagram")
                .contains("[correo]", "[teléfono]", "[enlace]");
    }

    @Test
    void keepsPricesAndDays() {
        assertThat(masker.mask("Lo entrego en 5 días por S/ 230")).isEqualTo("Lo entrego en 5 días por S/ 230");
    }
}
