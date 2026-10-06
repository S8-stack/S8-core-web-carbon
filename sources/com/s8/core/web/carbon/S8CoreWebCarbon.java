package com.s8.core.web.carbon;

import com.s8.api.S8;
import com.s8.api.meta.S8Module;

/**
 * 
 */
public class S8CoreWebCarbon {

	public final static S8Module MODULE = S8.MODULE_FACTORY.create("S8/S8-core-web-carbon", S8CoreWebCarbon.class, _ -> {
		//params.setWebSources("S8-core-bohr-atom");
	});
}
