package com.s8.core.web.carbon.elements;

import java.util.ArrayList;
import java.util.List;

import com.s8.base.io.files.mime.MimeType;
import com.s8.core.arch.silicon.SiliconEngine;
import com.s8.core.arch.titanium.handlers.h1.H1Handler;
import com.s8.core.web.carbon.CachePolicy;
import com.s8.core.web.carbon.core.ContainerModule;


/**
 * @author pc
 *
 */
public abstract class WebDiskElement extends H1Handler<Payload> {
	
	
	
	
	protected CachePolicy cacheControl = CachePolicy.DEBUG;
	
	
	/**
	 * Canonical web pathname
	 */
	private final String webPathname;
	
	
	protected final ContainerModule module;

	
	protected List<WebDiskElementWatcher> watchers;
	
	
	/**
	 * 
	 * @param webPathname
	 * @param cacheControl
	 */
	public WebDiskElement(ContainerModule module, String webPathname, CachePolicy cacheControl) {
		super();
		this.module = module;
		this.webPathname = webPathname;
		this.cacheControl = cacheControl;
		
		// watchers
		
	}

	public void addWatcher(WebDiskElementWatcher watcher) {
		if(watchers==null) {
			watchers = new ArrayList<>();
		}
		watchers.add(watcher);
	}
	
	public abstract MimeType getMimeType();
	

	/**
	 * <b>Canonical</b> Web pathname (pathname for web loading)
	 * @return
	 */
	public String getWebPathname() {
		return webPathname;
	}

	
	/**
	 * 
	 * @return cache control policy
	 */
	public CachePolicy getCacheControl() {
		return cacheControl;
	}

	
	
	
	
	/**
	 * 
	 */
	/*
	protected void unpark() {
		if(status==HTTP_Status.OK) {
			while(!callbacks.isEmpty()) {
				callbacks.poll().onSuccessfullyLoaded(getBytes());
			}
		}
		else {
			while(!callbacks.isEmpty()) {
				callbacks.poll().onFailedLoad(status, message);
			}
		}
	}*/

	/**
	 * Reset asset loaded status (post disk event notification)
	 */
	public abstract void reset();
	


	//protected abstract void clearCache();

	
	@Override
	public SiliconEngine getAppEngine() {
		return module.getApp();
	}





}
