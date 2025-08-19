package co.gov.dian.muisca.identidad.admin.rest.mfa.helper;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.log4j.Logger;


import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DAppTokenb2b;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;

public final class DAuthMFAUtils {
	
	public static DAppTokenb2b generarTokenCliente(Logger logger, String tipoAutenticacion, String tipoDoc, String numDoc, String password) {
		String ruta = System.getProperty("subsistema.auth.configuracion");
		try (InputStream input = new FileInputStream(ruta)) {
			Properties authConfiguracion = new Properties();
			authConfiguracion.load(input);
			
			String CLIENT_ID = authConfiguracion.getProperty("LLAVE_CLIENT_ID_SUBSYSTEM");
			String CLIENT_SECRET = authConfiguracion.getProperty("LLAVE_CLIENT_SECRET_SUBSYSTEM");
						
			String pass = getTextoDBase64(password);
			DAppTokenb2b appTokenb2b = new DAppTokenb2b();
			appTokenb2b.setClientId(CLIENT_ID); 
			appTokenb2b.setClientSecret(CLIENT_SECRET);
			appTokenb2b.setNit("");
			appTokenb2b.setNumeroDocumento(numDoc);
			appTokenb2b.setPassword(pass);
			appTokenb2b.setTipoDocumento(tipoDoc);
			appTokenb2b.setaNombre(tipoAutenticacion);			
			return appTokenb2b;
		} catch (Exception e) {
			logger.error("No se pudo generar el token del cliente", e);
			return null;
		}
	}
	
	public static DAppTokenb2b generarTokenUsuarioSistema(Logger logger) {
		String ruta = System.getProperty("subsistema.auth.configuracion");
		try (InputStream input = new FileInputStream(ruta)) {
			Properties authConfiguracion = new Properties();
			authConfiguracion.load(input);

			String CLIENT_ID = authConfiguracion.getProperty("LLAVE_CLIENT_ID_SUBSYSTEM");
			String CLIENT_SECRET = authConfiguracion.getProperty("LLAVE_CLIENT_SECRET_SUBSYSTEM");
			String TYPO_DOC = authConfiguracion.getProperty("TIPO_DOCUMENTO");
			String NIT = authConfiguracion.getProperty("NIT");
			String NUM_DOC = authConfiguracion.getProperty("NUMERO_DOCUMENTO");
			String PASS = authConfiguracion.getProperty("PASSWORD");

			DAppTokenb2b appTokenb2b = new DAppTokenb2b();
			appTokenb2b.setClientId(CLIENT_ID);
			appTokenb2b.setClientSecret(CLIENT_SECRET);
			appTokenb2b.setNit(NIT);
			appTokenb2b.setNumeroDocumento(NUM_DOC);
			appTokenb2b.setPassword(PASS);
			appTokenb2b.setTipoDocumento(TYPO_DOC);
			return appTokenb2b;
		} catch (Exception e) {
			logger.error("No se pudo genera el token de usuario de sistema", e);
			return null;
		}
	}	
	
	public static String getTextoDBase64(String textoOriginal) throws Exception {
		byte[] bytes = Base64.getDecoder().decode(textoOriginal.trim().getBytes(StandardCharsets.UTF_8));
		String valor = new String(bytes, StandardCharsets.UTF_8);
		return valor;
	}
	
	public static DToken tokenFromString(String value) {
	    DToken token = new DToken();
	    token.setAccessToken(extraerCampo(value, "accessToken"));
	    token.setIdToken(extraerCampo(value, "idToken"));
	    token.setTokenType(extraerCampo(value, "tokenType"));
	    token.setExpireIn(Integer.parseInt(extraerCampo(value, "expireIn")));
	    token.setRefreshToken(extraerCampo(value, "refreshToken"));
	    token.setClientId(extraerCampo(value, "clientId"));
	    return token;
	}

	private static String extraerCampo(String input, String campo) {
	    Pattern pattern = Pattern.compile(campo + "=([^,\\]]+)");
	    Matcher matcher = pattern.matcher(input);
	    if (matcher.find()) {
	        return matcher.group(1).trim();
	    }
	    return null;
	}
}
