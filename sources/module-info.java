/**
 * 
 * @author pierreconvert
 *
 */

import com.s8.api.meta.S8ModuleDescriptor;
import com.s8.core.web.carbon.S8CoreWebCarbon;


@S8ModuleDescriptor(def = S8CoreWebCarbon.class)
module com.s8.core.web.carbon {

	exports com.s8.core.web.carbon;

	/* <carbon> */
	exports com.s8.core.web.carbon.elements;
	
	exports com.s8.core.web.carbon.build;

	exports com.s8.core.web.carbon.core;
	/* </carbon> */

	
	/* <dependencies> */
	requires transitive com.s8.api;
	requires transitive com.s8.base.io.bytes;
	requires transitive com.s8.base.io.xml;
	
	requires transitive com.s8.core.arch.silicon;
	requires transitive com.s8.core.arch.titanium;
	requires transitive com.s8.core.web.helium;
	
	requires transitive com.s8.meta.aluminium;
	requires com.s8.tools;
	/* </dependencies> */


}