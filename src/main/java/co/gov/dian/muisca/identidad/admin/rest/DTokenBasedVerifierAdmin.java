package co.gov.dian.muisca.identidad.admin.rest;

import org.apache.log4j.Logger;
import org.restlet.Request;
import org.restlet.Response;
import org.restlet.security.Verifier;

import co.gov.dian.muisca.arquitectura.general.web.rest.api.DVerificadorToken;
import co.gov.dian.muisca.identidad.admin.rest.cuentausuario.helper.DEnumResourceCuentaUsuario;

public class DTokenBasedVerifierAdmin implements Verifier {

	private static Logger LOGGER = Logger.getLogger(DTokenBasedVerifierAdmin.class);

	/**
	 * 
	 */
	public int verify(Request request, Response response) {

		response.setAccessControlAllowOrigin("*");
		// Caso callback
		String rootRef = request.getRootRef().toString();
		String resourceRef = request.getResourceRef().toString();
		String nombreRecurso = resourceRef.substring(rootRef.length());

		if (nombreRecurso.startsWith(DEnumResourceCuentaUsuario.ACTIVACION_CUENTA_USUARIO.getRoute())) {
			return RESULT_VALID;
		} else {
			//return RESULT_VALID;
			LOGGER.debug(
					"Entra a verificar el token enviado en la cabecera, en este punto el usuario debería estar autenticado");
			Verifier verifier = new DVerificadorToken();
			return verifier.verify(request, response);
		}
	}
}
