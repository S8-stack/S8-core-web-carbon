package com.s8.core.web.carbon.core;

import com.s8.base.io.bytes.linked.LinkedBytes;
import com.s8.base.io.files.mime.MimeType;
import com.s8.core.arch.silicon.SiException;
import com.s8.core.arch.silicon.async.AsyncSiTask;
import com.s8.core.arch.silicon.async.MthProfile;
import com.s8.core.arch.titanium.handlers.h1.H1Handler;
import com.s8.core.web.carbon.elements.Payload;
import com.s8.core.web.carbon.elements.WebDiskElement;
import com.s8.core.web.helium.http.HTTP_Status;
import com.s8.core.web.helium.http2.headers.Http2HeaderField;
import com.s8.core.web.helium.http2.std.in.request.Http2Request;
import com.s8.core.web.helium.http2.std.out.response.Http2Response;


/**
 * 
 * @author pierreconvert
 *le figaro
 *
 */
public class CarbonWebTask implements AsyncSiTask {

	
	private final ContainerModule module;
	
	
	/**
	 * Might override the path header of the request for redirection purposes
	 */
	private final String webPathname;
	
	private final Http2Request request;


	/**
	 * 
	 * @param module
	 * @param request
	 */
	public CarbonWebTask(ContainerModule module, Http2Request request) {
		this(module, request.getPath(), request);
	}
	
	
	/**
	 * 
	 * @param module
	 * @param request
	 */
	public CarbonWebTask(ContainerModule module, String path, Http2Request request) {
		super();
		this.module = module;
		this.webPathname = path;
		this.request = request;
	}

	@Override
	public MthProfile profile() {
		return MthProfile.FX0;
	}
	
	@Override
	public void run() {


		// look-up
		WebDiskElement asset = module.getAsset(webPathname);

		if(asset!=null) {
			asset.access(new H1Handler.Callback<Payload>() {

				@Override
				public void onSuccessful(Payload payload) {
					sendBytes(asset, payload.bytes);
					/*
					if(asset.mime_getType()==MIME_Type.SVG) {
						System.out.println(new String(payload.bytes.bytes, StandardCharsets.UTF_8));
					}
					*/
				}

				@Override
				public void onFailed(SiException error) {
					//HTTP_Status status, String message
					sendError(HTTP_Status.byCode(error.code), error.getMessage());
				}

				
			});
		}
		else {
			
			sendError(HTTP_Status.NOT_FOUND, "Failed to find resource");
		}
	}

	public void sendBytes(WebDiskElement webAsset, LinkedBytes bytes) {

		Http2Response response = request.respond();
		

		
		//response.status = new Status(HTTP_Status.OK);
		response.appendHeader(Http2HeaderField.STATUS, Integer.toString(HTTP_Status.OK.code));

		// content-type
		MimeType mime_Type = webAsset.getMimeType();
		if(mime_Type!=null) {
			/*
				if(type.)) {
					contentType+="; charset="+type.getEncoding();	
				}
			 */
			//response.contentType = new ContentType(mime_Type.template);
			response.appendHeader(Http2HeaderField.CONTENT_TYPE, mime_Type.template);
		}

		
		//response.cacheControl = new CacheControl(webAsset.getCacheControl().value);
		response.appendHeader(Http2HeaderField.CACHE_CONTROL, webAsset.getCacheControl().value);

		// content-length
		//response.contentLength = new ContentLength(Long.toString(bytes.getBytecount()));
		response.appendHeader(Http2HeaderField.CONTENT_LENGTH, Long.toString(bytes.getBytecount()));

		response.appendDataFragment(bytes);
		response.send();
	}


	public void sendError(HTTP_Status status, String message) {

		byte[] bytes = message.getBytes();
		Http2Response response = request.respond();

		// headers
		//response.status = new Status(status);
		response.appendHeader(Http2HeaderField.STATUS, Integer.toString(status.code));
		
		// MIME_Type.get("text").getTemplate() == "text"
		//response.contentType = new ContentType(MimeType.TEXT);
		response.appendHeader(Http2HeaderField.CONTENT_TYPE, MimeType.TEXT.template);
		
		//response.contentLength = new ContentLength(Integer.toString(bytes.length));
		response.appendHeader(Http2HeaderField.CONTENT_LENGTH, Integer.toString(bytes.length));
		
		response.appendDataFragment(new LinkedBytes(bytes));

		response.send();

	}
	
	
	@Override
	public String describe() {
		return "(Carbon) RESPOND_TO_REQUEST task";
	}	

}
