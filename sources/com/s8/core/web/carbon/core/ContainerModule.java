package com.s8.core.web.carbon.core;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.s8.core.arch.silicon.SiliconEngine;
import com.s8.core.web.carbon.elements.WebDiskElement;
import com.s8.core.web.carbon.syntax.CarbonSyntax;


/**
 * 
 * @author pierreconvert
 *
 */
public class ContainerModule {
	
	private final SiliconEngine server;
	
	public final static int MAX_CONCURRENT_TASKS = 65536;


	//private Map<String, WebSourceModule> webSourcesModules;

	ConcurrentMap<String, WebDiskElement> assets;


	private boolean isVerbose;
	
	public ContainerModule(SiliconEngine server, boolean isVerbose) {
		super();
		
		this.server = server;

		// build map
		this.assets = new ConcurrentHashMap<>();

		// is verbose
		if(isVerbose) {
			System.out.println("[CarbonWebService]: adding assets...");
		}
	
		this.isVerbose = isVerbose;
	}
	
	


	public void appendAsset(String webPathname, WebDiskElement asset) {
		assets.put(webPathname, asset);
	}


	public WebDiskElement get(String webPathname) {
		return assets.get(webPathname);
	}

	

	public void start() throws Exception {
		// specifiying base
		WebDiskElement indexWebAsset = this.assets.get(CarbonSyntax.INDEX_WEB_PATHNAME);
		if(indexWebAsset==null) {
			throw new Exception("Missing /index.html");
		}
		this.assets.put(CarbonSyntax.ROOT_WEB_PATHNAME, indexWebAsset);

	}

	/**
	 * 
	 * @return
	 */
	public boolean isVerbose() {
		return isVerbose;
	}
	
	


	public static abstract class WebAssetOperator {

		private boolean hasBeenFound;

		public WebAssetOperator() {
			super();
			this.hasBeenFound = false;
		}

		public abstract void on(WebDiskElement asset);

		public boolean hasBeenFound() {
			return hasBeenFound;
		}
	}



	public WebDiskElement getAsset(String webPathname) {
		return assets.get(webPathname);
	}

	

	
	public void pushTask(FileDiskTask task) {
		server.pushAsyncTask(task);
	}

	public void stop() {
	}



	public boolean hasEntry(String webPathname) {
		return assets.containsKey(webPathname);
	}




	public SiliconEngine getApp() {
		return server;
	}

}
