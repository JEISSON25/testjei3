package co.gov.dian.muisca.identidad.admin.rest.resources.auth.preguntas;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface IDConsultarPreguntasUsuarioAuthResource {

	
	@Get
    Representation consultarPreguntas() throws Exception;
}
