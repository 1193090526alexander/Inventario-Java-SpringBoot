package com.helmer.inventario.service;

import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.enumeration.LayerException;

import java.io.Serial;

import static com.helmer.inventario.helper.StringHelper.EMPTY;

public class ServiceCustomException extends InventoryCustomException {
    @Serial
    private static final long serialVersionUID = -7581138972968503560L;

    /**
     * Crea una nueva instancia de ServiceCustomException con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error, o null si no hay una excepción raíz.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     */
    private ServiceCustomException(Exception rootException, String technicalMessage, String userMessage) {
        super(rootException, technicalMessage, userMessage, LayerException.SERVICE);
    }

    /**
     * Crea una excepción de servicio con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param userMesssage     El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException create(final String userMesssage, final String technicalMessage) {
        return new ServiceCustomException(new Exception(), technicalMessage, userMesssage);
    }

    /**
     * Crea una excepción de servicio con una excepción raíz, un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException create(final Exception rootException, final String userMessage,
                                                 final String technicalMessage) {
        return new ServiceCustomException(rootException, technicalMessage, userMessage);
    }

    /**
     * Crea una excepción de servicio con un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException createTechnicalException(final String technicalMessage) {
        return new ServiceCustomException(new Exception(), technicalMessage, EMPTY);
    }

    /**
     * Crea una excepción de servicio con una excepción raíz, un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException createTechnicalException(final Exception rootException, final String technicalMessage) {
        return new ServiceCustomException(rootException, technicalMessage, EMPTY);
    }

    /**
     * Crea una excepción de servicio con un mensaje amigable para el usuario y sin mensaje técnico.
     *
     * @param userMessage El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException createUserException(final String userMessage) {
        return new ServiceCustomException(null, userMessage, userMessage);
    }

    /**
     * Crea una excepción de servicio con un mensaje de negocio y una excepción raíz.
     *
     * @param businessMessage El mensaje de negocio que describe la causa del error.
     * @param rootException   La excepción raíz que causó este error.
     * @return Una nueva instancia de ServiceCustomException.
     */
    public static InventoryCustomException createBusinessException(final String businessMessage, final Exception rootException) {
        return new ServiceCustomException(rootException, businessMessage, EMPTY);
    }
    public static InventoryCustomException createBusinessException(
            final String technicalMessage,
            final String userMessage
    ) {
        return new ServiceCustomException(
                null,
                technicalMessage,
                userMessage
        );
    }

    /**
     * Envuelve una excepción personalizada en una excepción de negocio si no tiene un mensaje técnico.
     *
     * @param message   El mensaje de negocio que describe la causa del error.
     * @param exception La excepción personalizada existente que se va a envolver si no tiene un mensaje técnico.
     * @return Una excepción de negocio envuelta o la excepción personalizada original si ya tiene un mensaje técnico.
     */
    public static InventoryCustomException wrapException(final String message, final InventoryCustomException exception) {
        if (exception.isTechnicalException()) {
            return ServiceCustomException.createBusinessException(message, exception);
        }
        return exception;
    }
}
