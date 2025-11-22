package com.s8.core.web.carbon.elements.bundles;

import java.util.List;

import com.s8.base.io.bytes.linked.LinkedBytes;
import com.s8.base.io.files.mime.MimeType;
import com.s8.core.web.carbon.core.ContainerModule;
import com.s8.core.web.carbon.elements.CachePolicy;
import com.s8.core.web.carbon.elements.WebDiskElement;
import com.s8.core.web.carbon.elements.basics.BasicWebElement;

public class JS_BundleWebAsset extends BundleWebDiskElement {


	private int fragmentLength;

	private List<BasicWebElement> sources;

	private LinkedBytes bytes;

	public JS_BundleWebAsset(ContainerModule module, 
			String webPathname, 
			CachePolicy cacheControl, 
			int fragmentLength,
			List<BasicWebElement> sources) {
		super(module, webPathname, cacheControl);
		this.fragmentLength = fragmentLength;
		this.sources = sources;
		
		// add this bundle as a watcher for all sources
		for(WebDiskElement source : sources) {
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
	public BasicWebElement getSource(int index) {
		return sources.get(index);
	}


}
