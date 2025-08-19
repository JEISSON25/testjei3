/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest;

import org.apache.log4j.Logger;

import co.gov.dian.muisca.arquitectura.general.delegados.DBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusAccionesDelegate;
import co.gov.dian.muisca.arquitectura.interfaces.IDBusDelegateFactory;
import co.gov.dian.muisca.arquitectura.interfaces.implgenerica.comandos.DComandoAccion;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;

/**
 * <p>
 * Title: Proyecto MUISCA
 * </p>
 * <p>
 * Company: DIAN
 * </p>
 * <p>
 * Description: Clase que hereda de DRecurso y adiciona meetodo de obtener
 * accion en un contexto no transaccional
 * </p>
 * <p>
 * Copyright: Copyright (c) 2020
 * </p>
 * 20/11/2020
 * 
 * @author rsuarezc
 *
 */
public class DRecursoIdentidadAdminBase extends DRecurso {

	/**
	 * Logger
	 */
	private static final Logger LOGGER = Logger.getLogger(DRecursoIdentidadAdminBase.class);

	/**
	 * 
	 * Metodo que permite obtener un comando de Accion
	 *
	 * 
	 * 
	 * @param nombreComando   el nombre del comando a obtener
	 * 
	 * @param esTransaccional indica si el comando se obtiene en un contexto
	 * 
	 *                        transaccional
	 * 
	 * @return El objeto del comando invocado
	 * 
	 * @throws DExcepcion
	 * 
	 */

	@SuppressWarnings("unchecked")

	protected <T extends DComandoAccion> T getAccion(String nombreComando, boolean esTransaccional) throws DExcepcion {
		T miComando;
		IDBusDelegateFactory fac = DBusDelegateFactory.getInstance();
		try {
			IDBusAccionesDelegate miDelegado = fac.getDelegadoAcciones(nombreComando);
			DContextoSeguridad miContextoSeguridad = getContextoSeguridad();
			miDelegado.setContextoSeguridad(miContextoSeguridad);
			miComando = (T) miDelegado.getComando(nombreComando, esTransaccional);
			miComando.addEmisorComando(this.getNombreCmdProtector());
		} catch (DExcepcion ex) {
			LOGGER.error("Error DExcepcion..getAccion", ex);
			throw ex;
		} catch (Exception ex) {
			LOGGER.error("Error Exception..getAccion", ex);
			throw new DExcepcion(ex);
		}
		return miComando;

	}
}
