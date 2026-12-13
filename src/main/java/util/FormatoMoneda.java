package util;

import java.text.NumberFormat;
import java.util.Locale;

/** Convierte 88000 en "$ 88.000" (formato chileno, con punto de miles). */
public class FormatoMoneda {

    public static String formatear(int pesos) {
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        return "$ " + formato.format(pesos);
    }
}
