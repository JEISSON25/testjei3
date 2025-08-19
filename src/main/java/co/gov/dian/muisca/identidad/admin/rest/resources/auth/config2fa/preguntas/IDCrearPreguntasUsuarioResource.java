package co.gov.dian.muisca.identidad.admin.rest.resources.auth.config2fa.preguntas;

import org.restlet.representation.Representation;
import org.restlet.resource.Post;



public interface IDCrearPreguntasUsuarioResource {

	
	@Post
    Representation crearPreguntas(Representation contenido) throws Exception;
}
