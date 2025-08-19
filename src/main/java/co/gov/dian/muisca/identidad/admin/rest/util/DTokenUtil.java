package co.gov.dian.muisca.identidad.admin.rest.util;
import java.util.Calendar;
import java.util.Locale;
import java.util.ResourceBundle;

import org.apache.log4j.Logger;
import org.json.JSONObject;

import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.util.DPropiedadesMuisca;
import co.gov.dian.muisca.arquitectura.web.buses.DContextoSeguridad;

public class DTokenUtil {

	public static final Locale localizacionColombia = new Locale("es", "CO");
	public static final ResourceBundle propiedadesIdentidad = ResourceBundle.getBundle("identidad", localizacionColombia);
	public static DPropiedadesMuisca propiedadesArquitectura = DPropiedadesMuisca.getInstance();

	private static Logger LOGGER = Logger.getLogger(DTokenUtil.class);

	static final String clientId = propiedadesArquitectura.getProperty("LLAVE_CLIENT_ID_IDENTITY_SERVER");
	static final String clientSecret = propiedadesArquitectura.getProperty("LLAVE_CLIENT_SECRET_IDENTITY_SERVER");

	public static final JSONObject getInfoUsuario(DContextoSeguridad ctx) throws Exception {

		JSONObject obj = new JSONObject();
		if (ctx.getOrganizacion() == 2){
			obj.put("ANombrePropio", true);
			obj.put("NitUsuario", ctx.getNitUsuario());
			obj.put("NitOrganizacion", 0);
		}	else {
			obj.put("ANombrePropio", false);
			obj.put("NitOrganizacion", ctx.getNitOrganizacion());
			obj.put("NitUsuario", ctx.getNitUsuario());
		}
		//Tipo Identificacion
		obj.put("nombreOrganizacion", ctx.getNombreRazonSocialOrganizacion());
		obj.put("codigoUsuario", ctx.getUsuario());
		obj.put("nombreUsuario", ctx.getNombreRazonSocialUsuario());
		obj.put("fechaConsulta", Calendar.getInstance().getTimeInMillis());

		return obj;

	}	

	public static String getOrganizacion(String usuario) throws DExcepcion{
		String[] codigo = usuario.split("-");
		return codigo[1];	
	}
	
	
	public static String getCodigoUsuario(String codigoUsuario)  throws DExcepcion{		
		if(codigoUsuario!=null && !"".equals(codigoUsuario)) {
			String [] valoresIdentificacion = codigoUsuario.split("-");
			codigoUsuario = valoresIdentificacion[0];					
		}else {
			LOGGER.error("formato no valido codigo de usuario " + codigoUsuario);
			throw new DExcepcion("Error al obtener datos", "Error al obtener codigo de usuario en:  "+ codigoUsuario );
		}
		return codigoUsuario;
	}
	
	
	
	
}
