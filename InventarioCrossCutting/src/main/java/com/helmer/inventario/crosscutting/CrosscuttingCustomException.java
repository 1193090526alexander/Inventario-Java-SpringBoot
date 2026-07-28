package com.helmer.inventario.crosscutting;

import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.enumeration.LayerException;

import java.io.Serial;

import static com.helmer.inventario.helper.StringHelper.EMPTY;

public class CrosscuttingCustomException extends InventoryCustomException {
    @Serial
    private static final long serialVersionUID = -7581138972968503560L;

    /**
     * Crea una nueva instancia de ServiceCustomException con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error, o null si no hay una excepción raíz.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     */
    private CrosscuttingCustomException(Exception rootException, String technicalMessage, String userMessage) {
        super(rootException, technicalMessage, userMessage, LayerException.CROSSCUTTING);
    }

    /**
     * Crea una excepción de servicio con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param userMesssage     El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static CrosscuttingCustomException create(final String userMesssage, final String technicalMessage) {
        return new CrosscuttingCustomException(new Exception(), technicalMessage, userMesssage);
    }

    /**
     * Crea una excepción de servicio con una excepción raíz, un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static CrosscuttingCustomException create(final Exception rootException, final String userMessage,
                                                 final String technicalMessage) {
        return new CrosscuttingCustomException(rootException, technicalMessage, userMessage);
    }

    /**
     * Crea una excepción de servicio con un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static CrosscuttingCustomException createTechnicalException(final String technicalMessage) {
        return new CrosscuttingCustomException(new Exception(), technicalMessage, EMPTY);
    }

    /**
     * Crea una excepción de servicio con una excepción raíz, un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static CrosscuttingCustomException createTechnicalException(final Exception rootException, final String technicalMessage) {
        return new CrosscuttingCustomException(rootException, technicalMessage, EMPTY);
    }
}
