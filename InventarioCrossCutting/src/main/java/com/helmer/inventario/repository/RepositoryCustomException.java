package com.helmer.inventario.repository;

import com.helmer.inventario.InventoryCustomException;
import com.helmer.inventario.enumeration.LayerException;
import com.helmer.inventario.service.ServiceCustomException;

import java.io.Serial;

import static com.helmer.inventario.helper.StringHelper.EMPTY;

public class RepositoryCustomException extends InventoryCustomException {
    @Serial
    private static final long serialVersionUID = -7581138972968503560L;

    /**
     * Crea una nueva instancia de RepositoryCustomException con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error, o null si no hay una excepción raíz.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     */
    private RepositoryCustomException(Exception rootException, String technicalMessage, String userMessage) {
        super(rootException, technicalMessage, userMessage, LayerException.REPOSITORY);
    }

    /**
     * Crea una excepción de repositorio con un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param userMesssage     El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de RepositoryCustomException.
     */
    public static InventoryCustomException create(final String userMesssage, final String technicalMessage) {
        return new RepositoryCustomException(new Exception(), technicalMessage, userMesssage);
    }

    /**
     * Crea una excepción de repositorio con una excepción raíz, un mensaje técnico y un mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param userMessage      El mensaje amigable para el usuario que se muestra en la interfaz de usuario.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de RepositoryCustomException.
     */
    public static InventoryCustomException create(final Exception rootException, final String userMessage,
                                                 final String technicalMessage) {
        return new RepositoryCustomException(rootException, technicalMessage, userMessage);
    }

    /**
     * Crea una excepción de repositorio con un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de RepositoryCustomException.
     */
    public static InventoryCustomException createTechnicalException(final String technicalMessage) {
        return new RepositoryCustomException(new Exception(), technicalMessage, EMPTY);
    }

    /**
     * Crea una excepción de repositorio con una excepción raíz, un mensaje técnico y sin mensaje amigable para el usuario.
     *
     * @param rootException    La excepción raíz que causó este error.
     * @param technicalMessage El mensaje técnico que describe la causa del error.
     * @return Una nueva instancia de RepositoryCustomException.
     */
    public static InventoryCustomException createTechnicalException(final Exception rootException, final String technicalMessage) {
        return new RepositoryCustomException(rootException, technicalMessage, EMPTY);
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
