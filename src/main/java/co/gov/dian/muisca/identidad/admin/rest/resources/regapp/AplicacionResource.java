package co.gov.dian.muisca.identidad.admin.rest.resources.regapp;

import org.restlet.representation.Representation;
import org.restlet.resource.Get;

public interface AplicacionResource {


	
	@Get
    Representation represent() throws Exception;
}
