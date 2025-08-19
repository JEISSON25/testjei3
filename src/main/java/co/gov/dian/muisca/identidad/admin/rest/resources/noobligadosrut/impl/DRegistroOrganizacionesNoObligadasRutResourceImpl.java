/**
 * 
 */
package co.gov.dian.muisca.identidad.admin.rest.resources.noobligadosrut.impl;

import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.acciones.noobligadosrut.DCmdAccRegistroNoObligadosRut;
import co.gov.dian.muisca.identidad.admin.rest.helper.IDConstantesWebIdentidad;
import co.gov.dian.muisca.identidad.admin.rest.resources.noobligadosrut.IDRegistroOrganizacionesNoObligadasRutResource;
import co.gov.dian.muisca.identidad.general.to.noobligadosrut.DInformacionOrganizacionNoObligadaRutTO;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.constantes.noobligadosrut.DPathServicios;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.to.nooligadosrut.DInformacionOrganizacionNoObligadaRut;

/**
 * @author hbarraganb
 *
 */
public class DRegistroOrganizacionesNoObligadasRutResourceImpl extends DRecurso
		implements IDRegistroOrganizacionesNoObligadasRutResource {

	private static final Logger LOGGER = Logger.getLogger(DRegistroOrganizacionesNoObligadasRutResourceImpl.class);

	/*
	 * (non-Javadoc)
	 * 
	 * @see co.gov.dian.muisca.identidad.admin.rest.resources.noobligadosrut.
	 * IDRegistroOrganizacionesNoObligadasRutResource#registrar(org.restlet.
	 * representation. Representation)
	 */
	@Override
	public Representation registrar(Representation representation) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				// TODO Auto-generated method stub
				return DRegistroOrganizacionesNoObligadasRutResourceImpl.this.registrar(representation, recurso);
			}
		});
	}

	private Representation registrar(Representation representation, DRecurso recurso) throws Exception {
		try {
			LOGGER.info("Servicio de registro de organizaciones no obligadas a RUT...");
			String peticion = representation.getText();
			LOGGER.info("Petición recibida--> " + System.lineSeparator() + peticion);
			DInformacionOrganizacionNoObligadaRut organizacionNoObligadaRut = null;
			DInformacionOrganizacionNoObligadaRutTO to = null;
			try {
				organizacionNoObligadaRut = this.fromJSON(peticion, DInformacionOrganizacionNoObligadaRut.class);
				to = this.cargarTO(organizacionNoObligadaRut);
			} catch (Exception e) {
				definirStatusRespuesta(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"Error de estructura de datos", e.getMessage()));
			}

			DCmdAccRegistroNoObligadosRut cmdAccRegistroNoObligadosRut = this
					.getAccion("identidad.noobligadosrut.DCmdAccRegistroNoObligadosRut");
			cmdAccRegistroNoObligadosRut.inicializarConsultarPorIdentifcacion(to.getNumeroIdentificacion());
			cmdAccRegistroNoObligadosRut.ejecutar();
			if (cmdAccRegistroNoObligadosRut.getOrganizacionNoObligadaRut() != null) {
				definirStatusRespuesta(Status.CLIENT_ERROR_CONFLICT);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_CONFLICT.getCode(), "Error",
						"Organización ya registrada en el sistema"));
			}

			cmdAccRegistroNoObligadosRut.inicializarRegistrarOrganizacionBasico(to);
			cmdAccRegistroNoObligadosRut.ejecutar();
			if (cmdAccRegistroNoObligadosRut.getOrganizacionNoObligadaRut() == null) {
				definirStatusRespuesta(Status.SERVER_ERROR_INTERNAL);
				return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), "Error",
						"No se recibió respuesta del comando de registro"));
			}
			organizacionNoObligadaRut = this.cargarTO(cmdAccRegistroNoObligadosRut.getOrganizacionNoObligadaRut());
			return toJsonRepresentation(organizacionNoObligadaRut);
		} catch (DExcepcion e) {
			LOGGER.error(e.getMensajeDetallado(), e);

			definirStatusRespuesta(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), e.getMessage(),
					e.getMensajeDetallado()));
		} catch (Exception e) {
			LOGGER.error("Error en la ejecución del servicio de creación de beneficiarios", e);
			definirStatusRespuesta(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					IDConstantesWebIdentidad.MSG_ERROR_GENERAL, e.getMessage()));
		}
	}

	private DInformacionOrganizacionNoObligadaRutTO cargarTO(
			DInformacionOrganizacionNoObligadaRut organizacionNoObligadaRut) {
		DInformacionOrganizacionNoObligadaRutTO to = new DInformacionOrganizacionNoObligadaRutTO();
		to.setFechaFinVigencia(organizacionNoObligadaRut.getFechaFinVigencia());
		to.setFechaInicioVigencia(organizacionNoObligadaRut.getFechaInicioVigencia());
		to.setNombre(organizacionNoObligadaRut.getNombre());
		to.setNumeroIdentificacion(organizacionNoObligadaRut.getNumeroIdentificacion());
		to.setIdeDocumentoRegistro(organizacionNoObligadaRut.getIdeDocumentoRegistro());
		to.setIdeDireccionSeccional(organizacionNoObligadaRut.getIdeDireccionSeccional());

		return to;
	}

	private DInformacionOrganizacionNoObligadaRut cargarTO(DInformacionOrganizacionNoObligadaRutTO to) {
		DInformacionOrganizacionNoObligadaRut organizacionNoObligadaRut = new DInformacionOrganizacionNoObligadaRut();
		organizacionNoObligadaRut.setFechaFinVigencia(to.getFechaFinVigencia());
		organizacionNoObligadaRut.setFechaInicioVigencia(to.getFechaInicioVigencia());
		organizacionNoObligadaRut.setIdePersonaRut(to.getIdePersonaRut());
		organizacionNoObligadaRut.setNombre(to.getNombre());
		organizacionNoObligadaRut.setNumeroIdentificacion(to.getNumeroIdentificacion());
		organizacionNoObligadaRut.setIdeDocumentoRegistro(to.getIdeDocumentoRegistro());
		organizacionNoObligadaRut.setIdeDireccionSeccional(to.getIdeDireccionSeccional());

		return organizacionNoObligadaRut;
	}

	@Override
	public Representation consultar(Representation representaion) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				return DRegistroOrganizacionesNoObligadasRutResourceImpl.this.consultar(recurso);
			}
		});
	}

	private Representation consultar(DRecurso recurso) throws Exception {
		try {
			LOGGER.info("Servicio de consulta de organizaciones no obligadas a RUT por identificación...");
			String numeroIdentificacion = null;
			try {
				numeroIdentificacion = this.getRequestAttributes().get(DPathServicios.parametroIdentificacion) != null
						? this.getRequestAttributes().get(DPathServicios.parametroIdentificacion).toString()
						: null;
				if (numeroIdentificacion == null) {
					throw new Exception("Parámetro " + DPathServicios.parametroIdentificacion + " obligatorio");
				}
				LOGGER.info("Parámetro " + DPathServicios.parametroIdentificacion + ": " + numeroIdentificacion);
			} catch (Exception e) {
				definirStatusRespuesta(Status.CLIENT_ERROR_BAD_REQUEST);
				return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),
						"Error de estructura de datos", e.getMessage()));
			}

			DCmdAccRegistroNoObligadosRut cmdAccRegistroNoObligadosRut = this
					.getAccion("identidad.noobligadosrut.DCmdAccRegistroNoObligadosRut");
			cmdAccRegistroNoObligadosRut.inicializarConsultarPorIdentifcacion(numeroIdentificacion);
			cmdAccRegistroNoObligadosRut.ejecutar();
			if (cmdAccRegistroNoObligadosRut.getOrganizacionNoObligadaRut() != null) {
				DInformacionOrganizacionNoObligadaRut organizacionNoObligadaRut = this
						.cargarTO(cmdAccRegistroNoObligadosRut.getOrganizacionNoObligadaRut());
				return toJsonRepresentation(organizacionNoObligadaRut);
			} else {
				return null;
			}
		} catch (DExcepcion e) {
			LOGGER.error(e.getMensajeDetallado(), e);

			definirStatusRespuesta(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(), e.getMessage(),
					e.getMensajeDetallado()));
		} catch (Exception e) {
			LOGGER.error("Error en la ejecución del servicio de creación de beneficiarios", e);
			definirStatusRespuesta(Status.SERVER_ERROR_INTERNAL);
			return toJsonRepresentation(new DRESTErrorResponse(Status.SERVER_ERROR_INTERNAL.getCode(),
					IDConstantesWebIdentidad.MSG_ERROR_GENERAL, e.getMessage()));
		}
	}
}
