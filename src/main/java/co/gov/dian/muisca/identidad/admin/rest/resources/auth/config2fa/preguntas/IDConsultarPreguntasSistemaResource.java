package co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface IDConsultarPreguntasSistemaResource {

	
	@Get
    Representation consultarPreguntas() throws Exception;
}
