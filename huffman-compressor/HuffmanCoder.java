import java.util.Map;
import java.util.List;
import java.util.ArrayList;
public class Compresor {
    //Alfabeto Versión 2
    private static final Map<Integer, String> ALFABETO_V2 = Map.ofEntries(
            Map.entry(1, "00"),
            Map.entry(2, "01"),
            Map.entry(3, "100"),
            Map.entry(4, "101"),
            Map.entry(5, "1100"),
            Map.entry(6, "1101"),
            Map.entry(7, "11100"),
            Map.entry(8, "11101"),
            Map.entry(9, "11110"),
            Map.entry(0, "11111")
    );

    //Alfabeto Versión 4
    private static final Map<Integer, String> ALFABETO_V4 = Map.ofEntries(
            Map.entry(1, "00"),
            Map.entry(2, "100"),
            Map.entry(3, "101"),
            Map.entry(4, "1100"),
            Map.entry(5, "1101"),
            Map.entry(6, "11100"),
            Map.entry(7, "11101"),
            Map.entry(8, "111100"),
            Map.entry(9, "111101"),
            Map.entry(0, "111110")
    );
    private static final String SIMBOLO_IGUAL_V4 = "01";

    private static String codificarRacha(long longitud, int valor, Map<Integer, String> alfabeto) {
        StringBuilder codigoLongitud = new StringBuilder();

        if (longitud <= 9) {
            // Caso simple: N=1 a 9
            codigoLongitud.append(alfabeto.get((int)longitud));
        } else {
            // Caso N > 9: codificar dígito por dígito
            String textoLongitud = String.valueOf(longitud); // ej: 198 -> "198"

            for (char digito : textoLongitud.toCharArray()) {
                int numDigito = Character.getNumericValue(digito);
                codigoLongitud.append(alfabeto.get(numDigito));
            }
        }

        // Añadir el bit de color
        codigoLongitud.append(valor);
        return codigoLongitud.toString();
    }


    /*
    ALGORITMO VERSIÓN 2
     */
    public static String comprimirV2(String datosOriginales) {
        StringBuilder bitsComprimidos = new StringBuilder();
        int indice = 0;

        // 1. Primer Pase: Intentar comprimir todo
        while (indice < datosOriginales.length()) {
            // Leer la racha actual
            int valorActual = Character.getNumericValue(datosOriginales.charAt(indice));
            int longitudRacha = 0;

            while (indice < datosOriginales.length() &&
                    Character.getNumericValue(datosOriginales.charAt(indice)) == valorActual) {
                longitudRacha++;
                indice++;
            }

            // Codificar la racha usando el alfabeto V2
            String codigoRacha = codificarRacha(longitudRacha, valorActual, ALFABETO_V2);
            bitsComprimidos.append(codigoRacha);
        }

        // 2. Segundo Pase: Decidir si la compresión valió la pena
        int longitudOriginal = datosOriginales.length();
        int longitudComprimida = bitsComprimidos.length();

        if (longitudComprimida < longitudOriginal) {
            // Éxito: devolver "1" + datos comprimidos
            return "1" + bitsComprimidos.toString();
        } else {
            // Fracaso: devolver "0" + datos originales
            return "0" + datosOriginales;
        }
    }


    /*
    ALGORITMO VERSIÓN 4
     */
    public static String comprimirV4(String datosOriginales, int k) {
        StringBuilder bitsComprimidos = new StringBuilder();
        int indice = 0;

        // Buffers para los bloques de SÍMBOLOS
        List<String> bufferBloqueAnterior = new ArrayList<>();
        List<String> bufferBloqueActual = new ArrayList<>();

        // 1. Primer Pase: Comprimir
        while (indice < datosOriginales.length()) {
            // igual que V2
            int valorActual = Character.getNumericValue(datosOriginales.charAt(indice));
            int longitudRacha = 0;

            while (indice < datosOriginales.length() &&
                    Character.getNumericValue(datosOriginales.charAt(indice)) == valorActual) {
                longitudRacha++;
                indice++;
            }

            // Codificar la racha en un SÍMBOLO (ej: "E0")
            String simbolo = codificarRacha(longitudRacha, valorActual, ALFABETO_V4);

            // Lógica de Bloques
            bufferBloqueActual.add(simbolo);

            // Si el bloque actual está lleno
            if (bufferBloqueActual.size() == k) {
                // Comprobar si es igual al bloque anterior
                if (bufferBloqueActual.equals(bufferBloqueAnterior)) {
                    // Éxito: Añadir el símbolo "="
                    bitsComprimidos.append(SIMBOLO_IGUAL_V4);
                } else {
                    // Fracaso: Volcar el buffer de símbolos
                    for (String s : bufferBloqueActual) {
                        bitsComprimidos.append(s);
                    }
                }

                // Actualizar el buffer anterior y limpiar el actual
                bufferBloqueAnterior = new ArrayList<>(bufferBloqueActual); // Copia profunda
                bufferBloqueActual.clear();
            }
        }

        // Volcar los símbolos sobrantes (bloque incompleto al final)
        if (!bufferBloqueActual.isEmpty()) {
            for (String simbolo : bufferBloqueActual) {
                bitsComprimidos.append(simbolo);
            }
        }

        // 2. Segundo Pase: Decidir si la compresión valió la pena
        int longitudOriginal = datosOriginales.length();
        int longitudComprimida = bitsComprimidos.length();

        if (longitudComprimida < longitudOriginal) {
            return "1" + bitsComprimidos.toString();
        } else {
            return "0" + datosOriginales;
        }
    }

    //Ratio de Compresión (bits codificados/ bits originales)
    public static double RC(String Exp_original, String Result_v2){
        return (double)Result_v2.length() / Exp_original.length();
    }

    public static void Resultado(double RC){
        if(RC > 1){
            System.out.println("Expande");
        } else if (RC == 1){
            System.out.println("Se mantiene");
        }else{
            System.out.println("Comprime");
        }
    }

    public static void main(String[] args) {
        System.out.println("Pruebas del Algoritmo V2");

        // Experimento 1 - V2 (Larga)
        String v2_exp1 = "00000000000000000000111111111111111100"; // 38 bits
        String res_v2_exp1 = comprimirV2(v2_exp1);
        System.out.println("V2 Exp 1 (Larga): " + v2_exp1 + " (" + v2_exp1.length() + " bits)");
        System.out.println("Resultado:         " + res_v2_exp1 + " (" + res_v2_exp1.length() + " bits)");
        double RC1 = RC(v2_exp1, res_v2_exp1);
        System.out.println("RC: " + RC1); // RC = 18/38 = 0.47
        Resultado(RC1);


        // Experimento 2 - V2 (Media)
        String v2_exp2 = "0000001111"; // 10 bits
        String res_v2_exp2 = comprimirV2(v2_exp2);
        System.out.println("\nV2 Exp 2 (Media): " + v2_exp2 + " (" + v2_exp2.length() + " bits)");
        System.out.println("Resultado:        " + res_v2_exp2 + " (" + res_v2_exp2.length() + " bits)");
        double RC2 = RC(v2_exp2, res_v2_exp2);
        System.out.println("RC: " + RC2);// RC = 10/10 = 1.0
        Resultado(RC2);

        // Experimento 3 - V2 (Corta)
        String v2_exp3 = "001"; // 3 bits
        String res_v2_exp3 = comprimirV2(v2_exp3);
        System.out.println("\nV2 Exp 3 (Corta): " + v2_exp3 + " (" + v2_exp3.length() + " bits)");
        System.out.println("Resultado:        " + res_v2_exp3 + " (" + res_v2_exp3.length() + " bits)");
        double RC3 = RC(v2_exp3, res_v2_exp3);
        System.out.println("RC: " + RC3);// RC = 4/3 = 1.33...
        Resultado(RC3);

        System.out.println("\n Pruebas del Algoritmo V4 ");

        // Experimento V4
        String v4_exp = "000001111100000111110000011111"; // 30 bits
        int k = 2;

        String res_v4_exp = comprimirV4(v4_exp, k);
        System.out.println("V4 Exp (Híbrido): " + v4_exp + " (" + v4_exp.length() + " bits)");
        System.out.println("Resultado (k=2):  " + res_v4_exp + " (" + res_v4_exp.length() + " bits)");
        double RC4 = RC(v4_exp, res_v4_exp);
        System.out.println("RC: " + RC4);// RC = 15/30 = 0.5
        Resultado(RC4);


        //EXPERIMENTO CON IMAGEN 1 (144 bits)
        System.out.println("\n Compresión imagen real 1");
        String imagen = "000000000000111111111111000000000000111111111111000000000000111111111111000000000000111111111111000000000000111111111111000000000000111111111111";
        String imagen_expV4 = comprimirV4(imagen, k);
        String imagen_expV2 = comprimirV2(imagen);
        System.out.println("Imagen: " + imagen + " (" + imagen.length() + " bits)");

        //V2
        System.out.println("Resultado V2: " + imagen_expV2 + " (" + imagen_expV2.length() + " bits)");
        double RCimagenv2 = RC(imagen, imagen_expV2);
        System.out.println("RC: " + RCimagenv2);
        Resultado(RCimagenv2);

        //V4
        System.out.println("Resultado V4 (k=2):  " + imagen_expV4 + " (" + imagen_expV4.length() + " bits)");
        double RCimagenv4 = RC(imagen, imagen_expV4);
        System.out.println("RC: " + RCimagenv4);
        Resultado(RCimagenv4);

        //EXPERIMENTO CON IMAGEN 2 (144 bits)
        System.out.println("\n Compresión imagen real 2");
        String imagen2 = "100000000001010000000010001000000100000100001000000010010000000001100000000001100000000010010000000100001000001000000100010000000010100000000001";
        String imagen2_expV4 = comprimirV4(imagen2, k);
        String imagen2_expV2 = comprimirV2(imagen2);
        System.out.println("Imagen: " + imagen2 + " (" + imagen2.length() + " bits)");

        //V2
        System.out.println("Resultado V2: " + imagen2_expV2 + " (" + imagen2_expV2.length() + " bits)");
        double RCimagen2v2 = RC(imagen2, imagen2_expV2);
        System.out.println("RC: " + RCimagen2v2);
        Resultado(RCimagen2v2);

        //V4
        System.out.println("Resultado V4 (k=2):  " + imagen2_expV4 + " (" + imagen2_expV4.length() + " bits)");
        double RCimagen2v4 = RC(imagen2, imagen2_expV4);
        System.out.println("RC: " + RCimagen2v4);
        Resultado(RCimagen2v4);
    }
}
