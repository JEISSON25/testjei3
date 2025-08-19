package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.identidad.acciones.administracion.DCmdAccGestionAplicaciones;
import co.gov.dian.muisca.identidad.admin.rest.helper.IConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.util.DMapeador;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesPKTO;
import co.gov.dian.muisca.identidad.general.administracion.to.DAplicacionesTO;

public class GestionarUnaAplicacionResourceImpl extends DRecurso implements GestionarUnaAplicacionResource{

	@Override
	public Representation consultarAplicacion() throws Exception {
		Long idApp;
		try {
			idApp = Long.parseLong(getAttribute("idApp"));
		}catch (Exception e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					IConstantesWebIdentidad.MSG_ERROR_FORMATO_NIT,
					IConstantesWebIdentidad.MSG_ERROR_DETALLE_FORMATO_NIT));
		}
		
		DAplicacionesPKTO pk = new DAplicacionesPKTO();
		pk.setIdeAplicacion(idApp);
		
		DCmdAccGestionAplicaciones accion = (DCmdAccGestionAplicaciones)getAccion("identidad.administracion.DCmdAccGestionAplicaciones");

		DAplicacionesTO app = new DAplicacionesTO(pk, null);
		
		try {
			accion.inicializarConsultaAplicacionGestion(app);
			accion.ejecutar();
		}catch(DExcepcion e) {
			definirStatusExcepcion(Status.CLIENT_ERROR_BAD_REQUEST);
			return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
					e.getMessage(), e.getMensajeDetallado()));
		}
		return toJsonRepresentation( DMapeador.mapear(accion.getAplicacionTO()));
	}

}
