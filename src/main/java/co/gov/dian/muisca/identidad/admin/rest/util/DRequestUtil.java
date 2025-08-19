package co.gov.dian.muisca.identidad.admin.rest.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.restlet.Request;

import com.fasterxml.jackson.databind.ObjectMapper;

public class DRequestUtil {
	
	private static final ObjectMapper mapper = new ObjectMapper();


	public static String getIPRequestClient(Request request) {
		String ip = Request.getCurrent().getClientInfo().getAddress();
        
        // Para entornos con proxy/balanceador de carga
        String ipProxied = Request.getCurrent().getHeaders().getFirstValue("X-Forwarded-For", true);
        
        if (ipProxied != null && !ipProxied.isEmpty()) {
            ip = ipProxied.split(",")[0].trim();
        }
        return ip;
	}
	
	public static String convertirDateAISO(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(date);
    }	
		
    public static String toJsonString(Object objeto) {
    	if (objeto == null)
    		return "";
    	
        try {
            return mapper.writeValueAsString(objeto);
        } catch (Exception e) {
            throw new RuntimeException("Error al convertir a JSON", e);
        }
    }
}
