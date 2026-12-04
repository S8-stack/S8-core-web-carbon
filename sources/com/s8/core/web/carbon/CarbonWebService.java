package com.s8.core.web.carbon;

import com.s8.api.meta.S8Module;
import com.s8.api.meta.S8ModuleException;
import com.s8.api.meta.S8WebAssets;
import com.s8.api.meta.S8WebSources;
import com.s8.base.io.xml.annotations.XML_SetAttribute;
import com.s8.base.io.xml.annotations.XML_SetElement;
import com.s8.base.io.xml.annotations.XML_Type;
import com.s8.base.io.xml.codebase.XML_Codebase;
import com.s8.core.arch.silicon.SiliconEngine;
import com.s8.core.web.carbon.build.CarbonBuildContext;
import com.s8.core.web.carbon.build.WebElementsBuilder;
import com.s8.core.web.carbon.core.CarbonWebTask;
import com.s8.core.web.carbon.core.ContainerModule;
import com.s8.core.web.carbon.core.UpdateModule;
import com.s8.core.web.helium.http2.std.in.request.Http2Request;
import com.s8.meta.aluminium.modular.AlModuleUtilities;

/**
 * 
 * @author pierreconvert
 *
 */
public class CarbonWebService {


	@XML_Type(name = "CarbonWebServiceConfiguration")
	public static class Config {

	

		public boolean isVerbose;

		@XML_SetAttribute(name = "is-verbose")
		public void setVerbosity(boolean flag) {
			this.isVerbose = flag;
		}
		
		
		public String rootLocalPathname;
		
		@XML_SetElement(name = "root-local-path")
		public void setRootLocalPath(String pathname) {
			this.rootLocalPathname = pathname;
		}
		

		/**
		 * 
		 */
		public Config() {
			super();
		}
	}
	
	private final SiliconEngine app;

	private boolean isVerbose;

	private ContainerModule webModule;


	private UpdateModule updateModule;


	/**
	 * 
	 * @param xml_Context
	 * @param app
	 * @param config
	 * @throws Exception
	 */
	public CarbonWebService(ModuleLayer layer, SiliconEngine app, XML_Codebase xml_Context, Config config) throws Exception {
		super();

		this.app = app;
		this.isVerbose = config.isVerbose;
		this.updateModule = new UpdateModule(app, isVerbose);
		this.webModule = new ContainerModule(app, isVerbose);

		CarbonBuildContext context = new CarbonBuildContext(webModule, updateModule, true);
		
		
		/* load modules */
		layer.modules().forEach(module -> {
			if(isVerbose) {
				System.out.println("Loading web ressources of module : "+module.getName());
			}
			try {
				S8Module s8Module = AlModuleUtilities.retrieveS8Counterpart(module, false);
				if(s8Module != null) {
					
					
					/* sources */
					if(s8Module.hasWebSources()) {
						S8WebSources webSources = s8Module.getWebSources();
						
						WebElementsBuilder builder = new WebElementsBuilder(
								webSources.getLocalPath(), /* root path */
								CachePolicy.getAuto(S8CoreWebCarbon.MODULE.getGrade()), /* infer cache policy */
								webSources.isLoadingVerbose());
						
						builder.build(context);
					}
					
					/* assets */
					if(s8Module.hasWebAssets()) {
						S8WebAssets webAssets = s8Module.getWebAssets();
						
						WebElementsBuilder builder = new WebElementsBuilder(
								webAssets.getLocalPath(), /* root path */
								CachePolicy.STABLE, /* infer cache policy */
								webAssets.isLoadingVerbose());
						
						builder.build(context);
					}
					
				}
			}
			catch (IllegalArgumentException 
					| IllegalAccessException 
					| NoSuchFieldException 
					| SecurityException
					| S8ModuleException e) {
				e.printStackTrace();
			} 
			catch (Exception e) {
				e.printStackTrace();
			}
		});
	}


	public void start() throws Exception {

		// web module
		webModule.start();

		// update module
		updateModule.start();
	}


	/**
	 * Explicit path
	 * (might be different from the request.getPath() for redirection purposes).
	 * 
	 * @param request
	 */
	public void serve(String path, Http2Request request) {
		if(isVerbose) {
			System.out.println("---> CARBON: "+path);
		}
		app.pushAsyncTask(new CarbonWebTask(webModule, path, request));
	}
	
	/**
	 * 
	 * 
	 * @param request
	 */
	public void serve(Http2Request request) {
		if(isVerbose) {
			System.out.println("---> CARBON: "+request.getPath());
		}
		app.pushAsyncTask(new CarbonWebTask(webModule, request));
	}

	public void stop() {
		updateModule.stop();
	}
}
