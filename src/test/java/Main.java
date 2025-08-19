import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;



public class Main {

	private final static String ALGORITMO_CIFRADO = "AES";
	private final static String MODO_CIFRADO = "AES/CBC/PKCS5Padding";
	private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

	public static String cipher(String encriptionKey, String cleartext) throws Exception {

		byte[] iv = new byte[256 / 16];
		IvParameterSpec ivspec = new IvParameterSpec(iv);
		ivspec = new IvParameterSpec(new byte[16]);
		Cipher cipher = Cipher.getInstance(MODO_CIFRADO);
		SecretKeySpec skeySpec = new SecretKeySpec(encriptionKey.getBytes(StandardCharsets.UTF_8), ALGORITMO_CIFRADO);		

		cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivspec);
		byte[] encrypted = cipher.doFinal(cleartext.getBytes(StandardCharsets.UTF_8));

		byte[] encodedBytes = Base64.getEncoder().encode(encrypted);
		return new String(encodedBytes, StandardCharsets.UTF_8);

	}
	
	public static void main(String[] args) throws Exception { // Aqui relacionar client secret encription key y password

		encriptar();
	}

	public static void encriptar() throws Exception { // Aqui relacionar client secret encription key y password

		TimeZone timeZone = TimeZone.getTimeZone("America/Bogota");
		SimpleDateFormat formatterWithTimeZone = new SimpleDateFormat(DATE_FORMAT);
		formatterWithTimeZone.setTimeZone(timeZone);

		String key = "2023081820230818";

		//String dateNow = formatterWithTimeZone.format(new Date());
		// String cadena = "[" + clientSectre + "]" + "-" + "[" + dateNow + "]";

		String cadena = "1023394221";

		// String cadena2 = "[" + pass + "]" + "-" + "[" + dateNow + "]";

		// System.out.println(cadena2);
		// System.out.println(cipher(key, cadena));
		// System.out.println(cipher(key, cadena2));
		System.out.println("CADENA CODIFICADA: " + cipher(key, cadena));
		// System.out.println(URLEncoder.encode(cipher(key, cadena2)));
	}
	
//	public static void invocarServicio() throws Exception { // Aqui relacionar client secret encription key y password
//
//		try {
//		System.setProperty("javax.net.ssl.trustStore", "D:/MIDIANDIGITAL/keyStore_webServices.jks");
//		String clientId="SySUwrMNptLjfOkElNwsdFgLH14a";
//		String token="eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI5OTktMSIsImF1ZCI6WyJTeVNVd3JNTnB0TGpmT2tFbE53c2RGZ0xIMTRhIl0sImlzcyI6Imh0dHBzOlwvXC9tdWlzY2EuZGlhbi5nb3YuY28iLCJleHAiOjE2ODU1NDQxODEsImlhdCI6MTY4NTU0MDU4MSwicm9sIjoiaHR0cHM6XC9cL2dvb2dsZS5jb20uY28iLCJqdGkiOiI1ZDQ2MmUyNC1hNjZlLTRiMjctOTQxZS1hM2ZiZTViNDFiODkifQ.wx9HRouBJfmBpf1m5JaE4rf6ZYKNfFmkm3FVQuu_R_4";
//		String url = "https://apidesarrolloazure.dian.gov.co/identidad/2fa/v1/otps";
//		HttpPost postRequest = null;
//		Integer timeOut = 20000;
//		RequestConfig defaultRequestConfig = RequestConfig.custom().setConnectTimeout(timeOut.intValue()).setSocketTimeout(timeOut.intValue()).setConnectionRequestTimeout(timeOut.intValue()).build();
//		CloseableHttpClient closeableHttpClient = HttpClients.custom().setConnectionManager((HttpClientConnectionManager)new BasicHttpClientConnectionManager()).setDefaultRequestConfig(defaultRequestConfig).build();
//		postRequest = new HttpPost(url);
//		postRequest.addHeader("Authorization", 
//				MessageFormat.format("Bearer {0}", new Object[] { token }));
//		postRequest.addHeader("ClientId",clientId);
//		postRequest.addHeader("Content-Type", "application/json");
//		StringEntity strEntity = new StringEntity("sdfsdf", ContentType.APPLICATION_FORM_URLENCODED);
//		postRequest.setEntity((HttpEntity)strEntity);
//		HttpResponse status = closeableHttpClient.execute((HttpUriRequest)postRequest);
//		HttpEntity entity = status.getEntity();
//		String responseBody = EntityUtils.toString(entity);
//		if (status.getStatusLine().getStatusCode() != 200) {
//			String strMensaje = "Error\t" + status.getStatusLine().getStatusCode() + "\t" + status.getStatusLine().getReasonPhrase() + "\t" + responseBody;
//		} else {
//			//return responseBody;
//		} 
//	} catch (Exception d) {
//		d.printStackTrace();
//	}
//	}
}
