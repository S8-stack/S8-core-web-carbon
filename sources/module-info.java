/**
 * 
 * @author pierreconvert
 *
 */

import com.s8.core.web.carbon.S8CoreWebCarbon;
import com.s8.meta.modular.S8ModuleDescriptor;


@S8ModuleDescriptor(def = S8CoreWebCarbon.class)
module com.s8.core.web.carbon {

	exports com.s8.core.web.carbon;

	/* <carbon> */
	exports com.s8.core.web.carbon.assets;
	
	exports com.s8.core.web.carbon.build;

	exports com.s8.core.web.carbon.build.pointers;
	exports com.s8.core.web.carbon.build.pointers.basics;
	exports com.s8.core.web.carbon.build.pointers.bundles;
	exports com.s8.core.web.carbon.build.pointers.folder;
		
	exports com.s8.core.web.carbon.build.filters;
	exports com.s8.core.web.carbon.build.filters.basics;
	
	exports com.s8.core.web.carbon.build.sources;

	exports com.s8.core.web.carbon.web;
	/* </carbon> */

	
	/* <dependencies> */
	requires com.s8.meta;
	requires transitive com.s8.api;
	requires transitive com.s8.base.io.bytes;
	requires transitive com.s8.base.io.xml;
	
	requires transitive com.s8.core.arch.silicon;
	requires transitive com.s8.core.arch.titanium;
	requires transitive com.s8.core.web.helium;
	/* </dependencies> */


}