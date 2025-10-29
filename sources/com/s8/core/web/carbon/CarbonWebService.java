package com.s8.core.web.carbon;

import com.s8.base.io.xml.annotations.XML_SetAttribute;
import com.s8.base.io.xml.annotations.XML_SetElement;
import com.s8.base.io.xml.annotations.XML_Type;
import com.s8.base.io.xml.codebase.XML_Codebase;
import com.s8.core.arch.silicon.SiliconEngine;
import com.s8.core.web.carbon.build.CarbonBuildContext;
import com.s8.core.web.carbon.build.WebSourcesBuilder;
import com.s8.core.web.carbon.web.AssetContainerModule;
import com.s8.core.web.carbon.web.AssetUpdateModule;
import com.s8.core.web.carbon.web.CarbonWebTask;
import com.s8.core.web.helium.http2.messages.HTTP2_Message;
import com.s8.meta.build.S8BuildException;
import com.s8.meta.modular.S8Module;
import com.s8.meta.modular.S8ModuleUtilities;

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

	private AssetContainerModule webModule;


	private AssetUpdateModule updateModule;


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
		this.updateModule = new AssetUpdateModule(app, isVerbose);
		this.webModule = new AssetContainerModule(app, isVerbose);

		CarbonBuildContext context = new CarbonBuildContext(webModule, updateModule, true);
		
		layer.modules().forEach(module -> {
			try {
				S8Module s8Module = S8ModuleUtilities.retrieveS8Counterpart(module, false);
				if(s8Module != null && s8Module.hasWebSources()) {
					new WebSourcesBuilder(s8Module.getWebSources()).build(context);	
				}
			}
			catch (IllegalArgumentException 
					| IllegalAccessException 
					| NoSuchFieldException 
					| SecurityException
					| S8BuildException e) {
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
	 * 
	 * 
	 * @param request
	 */
	public void serve(HTTP2_Message request) {
		if(isVerbose) {
			System.out.println("---> CARBON: "+request.path.pathname);
		}
		app.pushAsyncTask(new CarbonWebTask(webModule, request));
	}

	public void stop() {
		// TODO
	}
}
