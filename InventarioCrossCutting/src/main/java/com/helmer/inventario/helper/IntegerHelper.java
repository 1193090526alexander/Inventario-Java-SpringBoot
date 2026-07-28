package com.helmer.inventario.helper;

import static com.helmer.inventario.helper.ObjectHelper.getDefaultIfNull;

public class IntegerHelper {
    /**
     * Valor constante que representa el entero cero (0).
     */
    public static final int ZERO = 0;
    //Tiempo de espera estimado para 10 segundo entre micro-servicios
    public static final long DEFAULT_TIMEOUT_MILLIS = 60000;

    // Evita la instanciación de la clase, ya que es de utilidad y no debe crearse instancias.
    private IntegerHelper() {
        super();
    }

    /**
     * Obtiene el valor entero proporcionado o el valor predeterminado si es nulo.
     *
     * @param value El valor entero que se verificará.
     * @return El valor entero proporcionado o el valor predeterminado si es nulo.
     */
    public static int getDefaultInteger(int value) {
        return getDefaultIfNull(value, ZERO);
    }
}
