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
public class X_TextWebAsset extends BasicWebAsset {
	
	public @Override MimeType mime_getType() { return MimeType.TEXT; }
	public @Override String getTypeName() { return "x (undefined)"; }

	/**
	 * 
	 */
	public X_TextWebAsset(AssetContainerModule module, 
			String webPathname, Path localPath, CachePolicy policy, int fragmentLength) {
		super(module, webPathname, localPath, policy, fragmentLength);
	}
	
}
