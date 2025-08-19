package co.gov.dian.muisca.identidad.admin.rest;

import org.restlet.Application;
import org.restlet.Restlet;
import org.restlet.data.ChallengeScheme;
import org.restlet.routing.Router;
import org.restlet.security.ChallengeAuthenticator;
import org.restlet.security.Verifier;
import org.restlet.service.CorsService;

import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.helper.DEnumResourceCuentaUsuario;
import co.gov.dian.muisca.identidad.admin.rest.helper.noobligadosrut.DPathServiciosEnum;
import co.gov.dian.muisca.identidad.admin.rest.mfa.impl.DConsumirAuthMFAResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.mfa.impl.DValidarAuthMFAResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.nuevacuenta.helper.DEnumResourceNuevaCuentaUsuario;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.DCambioClaveAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.DCambioClaveUsuarioAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas.DConsultarPreguntasSistemaResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas.DPreguntasUsuarioConfig2faResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.correo.DCorreoUsuarioAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.preguntas.DPreguntasUsuarioAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar.DConsultarMediosRecuperacionAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar.DEnviarOTPAuthResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.cuentausuario.DCuentaUsuarioOperacionesImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.noobligadosrut.impl.DRegistroOrganizacionesNoObligadasRutResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.nuevacuenta.DCuentaNoObligadoRutOperacionesImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.DConsumoOTPResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.DDatosOTPResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.otp.DDatosOTPsResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.AplicacionResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.AplicacionesResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.GestionarAplicacionesResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.GestionarUnaAplicacionResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.HabilitadasSinRegistrarResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.HabilitarAplicacionesResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.HabilitarUnaAplicacionResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.ObtenerUsuariosSistemaOrganizacionImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.RegistroAdministradorAplicacionesResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.RegistroAdministradorUnaAplicacionResourceImpl;
import co.gov.dian.muisca.identidad.admin.rest.resources.regapp.RegistroAplicacionesResourceImpl;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServicios;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServiciosOtp;

public class DIDNWebApiApplication  extends Application {

	
	public DIDNWebApiApplication() {
		super();
		final CorsService corsService = new CorsService();
		corsService.setAllowedOrigins(new java.util.HashSet<String>(java.util.Arrays.asList("*")));
		corsService.setAllowedCredentials(true);
		corsService.setSkippingResourceForCorsOptions(true);
		corsService.setAllowingAllRequestedHeaders(true);
		this.getServices().add(corsService);
		this.setStatusService(new co.gov.dian.muisca.arquitectura.general.web.rest.api.DEstadoServicio());
	}
	
	/**
	 * @return
	 */
	public Router createApiRouter(){
		
		final Router apiRouter = new Router(getContext());
		
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_PREGUNTAS_AUTENTICACION,DPreguntasUsuarioAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CORREO_AUTENTICACION,DCorreoUsuarioAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CONSULTA_CORREO,DCorreoUsuarioAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_PREGUNTAS_CONFIGURACION,DPreguntasUsuarioConfig2faResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CONSULTAR_PREGUNTAS_DEFINICION,DConsultarPreguntasSistemaResourceImpl.class);	
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CAMBIAR_CLAVE,DCambioClaveUsuarioAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_GENERAR_OTP_AZURE_MFA,DValidarAuthMFAResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CONSUMIR_OTP_AZURE_MFA, DConsumirAuthMFAResourceImpl.class);
		apiRouter.attach(DPathServiciosOtp.RUTA_SERVICIO_OTP,DDatosOTPResourceImpl.class);
		apiRouter.attach(DPathServiciosOtp.RUTA_SERVICIO_OTP_CONSUMO,DConsumoOTPResourceImpl.class);
		apiRouter.attach(DPathServiciosOtp.RUTA_SERVICIO_OTPS,DDatosOTPsResourceImpl.class);	
		
		//Nuevo end point para recuperar contraseñas
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CONSULTA_METODOS,DConsultarMediosRecuperacionAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_GENERAR_OTP,DEnviarOTPAuthResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_CAMBIAR_CLAVE1,DCambioClaveAuthResourceImpl.class);
		//
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_APPLICACIONES,AplicacionesResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_APPLICACIONES_REGISTRO, RegistroAplicacionesResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_APPLICACIONES_APLICACION, AplicacionResourceImpl.class);	
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_USUARIOSAPP, ObtenerUsuariosSistemaOrganizacionImpl.class);
		//Activar cuenta
		apiRouter.attach(DEnumResourceCuentaUsuario.ACTIVACION_CUENTA_USUARIO.getRoute(), DCuentaUsuarioOperacionesImpl.class);
		//
		
		//:) Crear nuevo usuario acceder SIE como personas naturales que no están obligadas a tener RUT
		apiRouter.attach(DEnumResourceNuevaCuentaUsuario.NUEVA_CUENTA_USUARIO.getRoute(), DCuentaNoObligadoRutOperacionesImpl.class);
		
		// No obligados a RUT
		apiRouter.attach(DPathServiciosEnum.RUTA_SERVICIO_ORGANIZACIONES_NO_OBLIGADAS_A_RUT.getRoute(), DRegistroOrganizacionesNoObligadasRutResourceImpl.class);
		apiRouter.attach(DPathServiciosEnum.RUTA_SERVICIO_ORGANIZACION_NO_OBLIGADA_A_RUT.getRoute(), DRegistroOrganizacionesNoObligadasRutResourceImpl.class);
	
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_GESTIONAR_APLICACIONES, GestionarAplicacionesResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_GESTIONAR_UNA_APLICACION, GestionarUnaAplicacionResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_HABILITAR_APLICACIONES, HabilitarAplicacionesResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_HABILITAR_UNA_APLICACION, HabilitarUnaAplicacionResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_REGISTRAR_APLICACIONES, RegistroAdministradorAplicacionesResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_REGISTRAR_UNA_APLICACION, RegistroAdministradorUnaAplicacionResourceImpl.class);
		apiRouter.attach(DPathServicios.RUTA_SERVICIO_HABILITADAS_SIN_REGISTRAR, HabilitadasSinRegistrarResourceImpl.class);
		
		return apiRouter;
	}
	
	/* (non-Javadoc)
	 * @see org.restlet.Application#createInboundRoot()
	 */
	public Restlet createInboundRoot(){
		// Router for the API's resources
		final Router apiRouter = this.createApiRouter();
		// Protect the set of resources
		return this.createApiGuard(apiRouter);
	}
	
	/**
	 * @param next
	 * @return
	 */
	private ChallengeAuthenticator createApiGuard(final Restlet next){
		final ChallengeAuthenticator apiGuard = new ChallengeAuthenticator(getContext(), ChallengeScheme.HTTP_OAUTH_BEARER, "realm");
		// Verifier : to check authentication
		final Verifier verifier = new DTokenBasedVerifierAdmin();
		apiGuard.setVerifier(verifier);
		// Enroler : add authorization roles
		// You can also create your own authentication/authorization system by
		// creating classes extending SecretVerifier or LocalVerifier (for
		// authentication) and Enroler (for authorization) and set these to the
		// guard.
		apiGuard.setNext(next);
		// In case of anonymous access supported by the API.
		apiGuard.setOptional(false);
		return apiGuard;
	}
	
	


}
