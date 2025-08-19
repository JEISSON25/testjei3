package co.gov.dian.muisca.identidad.admin.rest.resources.auth.preguntas;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;

public interface IDValidarPreguntasUsuarioAuthResource {

	
	@Post
	Representation validarPreguntas(Representation contenido) throws Exception;
}
