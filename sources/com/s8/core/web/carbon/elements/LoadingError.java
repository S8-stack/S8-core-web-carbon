package com.s8.core.web.carbon.elements;

import com.s8.core.web.helium.http.HTTP_Status;

public class LoadingError {


	public final HTTP_Status status;
	
	public final String message;
	

	public LoadingError(HTTP_Status status, String message) {
		super();
		this.status = status;
		this.message = message;
	}
	
	
}
