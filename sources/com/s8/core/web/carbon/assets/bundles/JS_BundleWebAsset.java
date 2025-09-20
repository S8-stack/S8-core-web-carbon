package com.s8.core.web.carbon.assets.bundles;

import java.util.List;

import com.s8.base.io.bytes.linked.LinkedBytes;
import com.s8.base.io.files.mime.MimeType;
import com.s8.core.web.carbon.assets.CachePolicy;
import com.s8.core.web.carbon.assets.WebAsset;
import com.s8.core.web.carbon.assets.basics.BasicWebAsset;
import com.s8.core.web.carbon.web.AssetContainerModule;

public class JS_BundleWebAsset extends BundleWebAsset {


	private int fragmentLength;

	private List<BasicWebAsset> sources;

	private LinkedBytes bytes;

	public JS_BundleWebAsset(AssetContainerModule module, 
			String webPathname, 
			CachePolicy cacheControl, 
			int fragmentLength,
			List<BasicWebAsset> sources) {
		super(module, webPathname, cacheControl);
		this.fragmentLength = fragmentLength;
		this.sources = sources;
		
		// add this bundle as a watcher for all sources
		for(WebAsset source : sources) {
			source.addWatcher(this);
		}
	}

	@Override
	public MimeType getMimeType() {
		return MimeType.JS;
	}
	

	/**
	 * 
	 */
	public void concatenate() {
		int nFragments = sources.size();
		LinkedBytes head = null, tail = null, fragmentBytes;
		for(int i=0; i<nFragments; i++) {
			fragmentBytes = fragments[i];
			if(head==null) {
				head = fragmentBytes;
				tail = fragmentBytes.tail();
			}
			else {
				tail = tail.append(fragmentBytes);
			}
		}

		// recut
		bytes = head.recut(fragmentLength);
	}

	@Override
	public LinkedBytes getBytes() {
		if(bytes==null) {
			concatenate();
		}
		return bytes;
	}

	@Override
	public int getNbSources() {
		return sources.size();
	}

	@Override
	public BasicWebAsset getSource(int index) {
		return sources.get(index);
	}


}
