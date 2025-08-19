package co.gov.dian.muisca.identidad.admin.rest.resources.auth.recuperar;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.Timestamp;
import java.text.MessageFormat;

import javax.net.ssl.SSLContext;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import org.restlet.data.Status;
import org.restlet.representation.Representation;
import co.gov.dian.muisca.arquitectura.general.excepcion.DExcepcion;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRESTErrorResponse;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.DRecurso;
import co.gov.dian.muisca.arquitectura.general.web.rest.api.IRESTScriptlet;
import co.gov.dian.muisca.identidad.admin.rest.api.auth.DRecursoIdentidadAuth;
import co.gov.dian.muisca.identidad.admin.rest.resources.auth.helper.IDConstantesAuth;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.constantes.DValoresDominio;
import co.gov.dian.muisca.inventario.acciones.api.analiticaservicios.general.to.DServicioEvento;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.auth.constantes.DPathServiciosOtp;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.general.recuperacion.to.DRespuestaRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DConvertidorFechaISO8601;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.helper.impl.DRecursoURLAzure;
import co.gov.dian.muisca.inventario.acciones.api.identidad.admin.metodos.recuperacion.DCmdAccMetodosRecuperacion;
import co.gov.dian.muisca.inventario.acciones.api.identidad.general.to.DToken;

public class DEnviarOTPAuthResourceImpl  extends DRecursoIdentidadAuth implements IDEnviarOTPAuthResource {


	private static final Logger logger = Logger.getLogger(DEnviarOTPAuthResourceImpl.class);

	@Override
	public Representation generarOtp(Representation contenido) throws Exception {
		return ejecutarScriptlet(new IRESTScriptlet() {

			@Override
			public Representation ejecutar(DRecurso recurso) throws Exception {
				logger.info("Inicio de solicitud de autorizacion");
				recurso.getResponse().setAccessControlAllowOrigin("*");
				DDocumento documento = null;	
				if (contenido == null) {
					String msg = "No existe un contenido en la petición";
					logger.error(msg);
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status. CLIENT_ERROR_BAD_REQUEST.getCode(), msg, msg));
				} 
				try {
					String valIdentificacion = contenido.getText();
					documento = fromJSON(valIdentificacion, DDocumento.class);
				} catch (Exception e) {
					String msg = "Error en el proceso mapeo de documento";
					logger.error(msg, e);
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),msg,"Error interpretando objeto de la solicitud"));
				}
				if(documento==null) {
					String msg = "Error en el proceso mapeo de documento";
					getResponse().setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
					return toJsonRepresentation(new DRESTErrorResponse(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),msg,"Error interpretando objeto de la solicitud"));
				}

				DServicioEvento servicioEvento = new DServicioEvento();
				servicioEvento.setFechaInicio(DConvertidorFechaISO8601.toFechaISO8601Local(new Timestamp(System.currentTimeMillis())));
				servicioEvento.setIdServicio(DValoresDominio.servCambioRecuperacionPasswordCorreo);
				servicioEvento.setClientId(getClientIdFromHeader());
				servicioEvento.setIdPersona(getContextoSeguridad().getIdePersona());
				try {
					cargarInformacionIdentificacionBase64(documento.getDocumento());
				}catch(Exception e) {					
					String msg = "Error al momento de cargar la informacion de identificacion para solicitud de autorizacion.";
					logger.error(msg,e);
					return crearErrorRest(msg,Status.CLIENT_ERROR_BAD_REQUEST, e);
				}
				try {
					DToken token =new DToken();
					token.setClientId(getClientIdFromHeader());
					token.setIdToken(getTokenFromHeader());
					DCmdAccMetodosRecuperacion cmdAccMetodosRecuperacion = getAccion(IDConstantesAuth.comandoAccionRecuperacion);
					cmdAccMetodosRecuperacion.inicializarEnvioOTP(tipoDocumento, numeroIdentificacion, documento.getMedioRecuperacion().getTipo(),token);
					cmdAccMetodosRecuperacion.ejecutar();
					DRespuestaRecuperacion respuesta =  cmdAccMetodosRecuperacion.getRespuesta();
					if(respuesta==null || respuesta.getStatus()!=200)
						respuesta = generarOTPAzure(token,cmdAccMetodosRecuperacion.getSolicitud(),1);
					if(respuesta==null) {
						respuesta = new DRespuestaRecuperacion(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),"No fue posible conectar el servicio de generación de OPT");
					}
					servicioEvento.setExitoso(true);
					if(respuesta.getStatus().intValue()!=200) {
						recurso.getResponse().setStatus(Status.valueOf(respuesta.getStatus()));
						servicioEvento.setExitoso(false);
					}
					else {
						respuesta.setMensaje("Codigo OTP enviado a "+documento.getMedioRecuperacion().getValor()+" exitosamente.");
					}
					registrarEventoServicioIdentidad(servicioEvento);
					return toJsonRepresentation(respuesta);

				}catch(DExcepcion e) {

					String msg = "Error ejecutando comando de solicitud de autorizacion.";		
					logger.error(msg,e);
					servicioEvento.setExitoso(false);
					registrarEventoServicioIdentidad(servicioEvento);
					return crearErrorRest(msg,Status.SERVER_ERROR_INTERNAL, e);
				}
			}

		});
	}

//		private DRespuestaRecuperacion generarOTPAzure(DToken token,String soli) throws DExcepcion {
//			try {
//				
//				String url = DRecursoURLAzure.urlServicioRest(DPathServiciosOtp.RUTA_SERVICIO_NUBE_GENERAR_OTP);
//				//System.setProperty("javax.net.ssl.trustStore", DRecursoURLAzure.obtenerPathKeystore());
//				System.out.println("trustStore: "+System.getProperty("javax.net.ssl.trustStore"));
//				System.out.println("trustStorePassword: "+System.getProperty("javax.net.ssl.trustStorePassword"));
//				System.out.println("keyStore: "+System.getProperty("javax.net.ssl.keyStore"));
//				System.out.println("keyStorePassword: "+System.getProperty("javax.net.ssl.keyStorePassword"));
//				System.out.println("url: "+url);
//				
//				HttpPost postRequest = null;
//				Integer timeOut = 20000;
//				RequestConfig defaultRequestConfig = RequestConfig.custom().setConnectTimeout(timeOut.intValue()).setSocketTimeout(timeOut.intValue()).setConnectionRequestTimeout(timeOut.intValue()).build();
//				CloseableHttpClient closeableHttpClient = HttpClients.custom().setConnectionManager((HttpClientConnectionManager)new BasicHttpClientConnectionManager()).setDefaultRequestConfig(defaultRequestConfig).build();
//				postRequest = new HttpPost(url);
//				postRequest.addHeader("Authorization", 
//						MessageFormat.format("Bearer {0}", new Object[] {token.getIdToken()}));
//				postRequest.addHeader("ClientId",token.getClientId());
//				postRequest.addHeader("Content-Type", "application/json");
//				StringEntity strEntity = new StringEntity(soli, ContentType.APPLICATION_FORM_URLENCODED);
//				postRequest.setEntity((HttpEntity)strEntity);
//				HttpResponse status = closeableHttpClient.execute((HttpUriRequest)postRequest);
//				HttpEntity entity = status.getEntity();
//				String responseBody = EntityUtils.toString(entity);
//				if (status.getStatusLine().getStatusCode() != 200) {
//					String strMensaje = "Error\t" + status.getStatusLine().getStatusCode() + "\t" + status.getStatusLine().getReasonPhrase() + "\t" + responseBody;
//					return new DRespuestaRecuperacion(status.getStatusLine().getStatusCode(),strMensaje);
//				} else {
//					return new DRespuestaRecuperacion(status.getStatusLine().getStatusCode(),"Codigo OTP enviado");
//				} 
//			
//			} catch (Exception e) {
//				logger.error("---------->Error en la ejecución de la petición" + DCmdApiAccGenerarOTPImpl.class.getName(), e);
//				e.printStackTrace();
//				return new DRespuestaRecuperacion(Status.CLIENT_ERROR_BAD_REQUEST.getCode(),"Error en la ejecución de la petición");
//			}
//		}

	private DRespuestaRecuperacion generarOTPAzure(DToken token,String soli,int i) {
		try {
			String url = DRecursoURLAzure.urlServicioRest(DPathServiciosOtp.RUTA_SERVICIO_NUBE_GENERAR_OTP);

			HttpClientBuilder clientBuilder = HttpClientBuilder.create();
			SSLConnectionSocketFactory sslConSocFactory = null;
			SSLContext sslContext = getSSLContext();
			if (sslContext != null) {
				sslConSocFactory = new SSLConnectionSocketFactory(sslContext,
						SSLConnectionSocketFactory.getDefaultHostnameVerifier());
				clientBuilder.setSSLSocketFactory(sslConSocFactory);
			}
			//
			CloseableHttpClient httpClient2 = clientBuilder.build();

			HttpPost postRequest = new HttpPost(url);
			postRequest.addHeader("Authorization", 
					MessageFormat.format("Bearer {0}", new Object[] { token.getIdToken() }));
			postRequest.addHeader("ClientId",token.getClientId());
			postRequest.addHeader("Content-Type", "application/json");
			StringEntity strEntity = new StringEntity(soli, ContentType.APPLICATION_FORM_URLENCODED);
			postRequest.setEntity((HttpEntity)strEntity);
			HttpResponse status = httpClient2.execute((HttpUriRequest)postRequest);
			HttpEntity entity = status.getEntity();
			String responseBody = EntityUtils.toString(entity);
			if (status.getStatusLine().getStatusCode() != 200) {
				String strMensaje = "Error\t" + status.getStatusLine().getStatusCode() + "\t" + status.getStatusLine().getReasonPhrase() + "\t" + responseBody;
				return new DRespuestaRecuperacion(status.getStatusLine().getStatusCode(),strMensaje);
			} else {
				return new DRespuestaRecuperacion(status.getStatusLine().getStatusCode(),"Codigo OTP enviado");
			} 
		} catch (Exception e) {
			//
			logger.error(
					"Error en envio de correo a traves de SendGrid - Exception, no es posible enviar el correo a traves del servicio de SendGrid",
					e);
		}

		return null;

	}

	public static SSLContext getSSLContext() throws Exception {
		FileInputStream fileInputStream = null;
		try {
			String keyStoreType = "JKS";
			String wsKeystoreRuta = DRecursoURLAzure.obtenerPathKeystore();
			String wsKeystorePsw = DRecursoURLAzure.obtenerPasswKeystore();

			String kesStorePswOfuscado = (wsKeystorePsw != null && !wsKeystorePsw.isEmpty())
					? String.valueOf("****").concat(wsKeystorePsw.substring(wsKeystorePsw.length() - 1))
							: "";
					StringBuilder sb = new StringBuilder("keyStoreType:");
					sb.append(keyStoreType).append(" wsKeystoreRuta:").append(wsKeystoreRuta).append(" wsKeystorePsw")
					.append(kesStorePswOfuscado);
					logger.info("Datos configuracion SSL/TLS: " + sb.toString());

					KeyStore trustStore = KeyStore.getInstance(keyStoreType);
					File truststore2 = new File(wsKeystoreRuta);
					//
					fileInputStream = new FileInputStream(truststore2);
					trustStore.load(fileInputStream, wsKeystorePsw.toCharArray());
					// return SSLContexts.custom().loadTrustMaterial(trustStore, new
					// TrustSelfSignedStrategy()).build();
					return SSLContexts.custom().loadTrustMaterial(trustStore, new TrustStrategy() {
						public boolean isTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
							//
							return true;
						}
					}).build();
					//
		} catch (KeyManagementException e) {
			logger.error("Error en configuracion SSL/TLS KeyManagementException", e);
		} catch (KeyStoreException e) {
			logger.error("Error en configuracion SSL/TLS KeyStoreException", e);
		} catch (FileNotFoundException e) {
			logger.error("Error en configuracion SSL/TLS FileNotFoundException", e);
		} catch (NoSuchAlgorithmException e) {
			logger.error("Error en configuracion SSL/TLS NoSuchAlgorithmException", e);
		} catch (CertificateException e) {
			logger.error("Error en configuracion SSL/TLS CertificateException", e);
		} catch (IOException e) {
			logger.error("Error en configuracion SSL/TLS IOException", e);
		} finally {
			if (fileInputStream != null) {
				try {
					fileInputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
					logger.error("Error en configuracion SSL/TLS close InputStream", e);
				}
			}
		}
		//
		return null;
	}

}
