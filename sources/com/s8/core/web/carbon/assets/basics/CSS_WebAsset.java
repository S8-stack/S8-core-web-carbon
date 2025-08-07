package com.s8.core.web.carbon.assets.basics;

import java.nio.file.Path;

import com.s8.base.io.files.mime.MimeType;
import com.s8.core.web.carbon.assets.CachePolicy;
import com.s8.core.web.carbon.web.AssetContainerModule;


/**
 * 
 * @author pierreconvert
 *
 */
public class CSS_WebAsset extends BasicWebAsset {

	@Override
	public MimeType mime_getType() {
		return MimeType.CSS;
	}
	

	@Override
	public String getTypeName() {
		return "CSS";
	}

	/**
	 * 
	 */
	public CSS_WebAsset(AssetContainerModule module,
			String webPathname, 
			Path path, 
			CachePolicy policy, 
			int fragmentLength) {
		super(module, webPathname, path, policy, fragmentLength);
	}



	
	
}
