package com.s8.core.web.carbon.elements.basics;

import java.io.IOException;
import java.nio.file.Path;

import com.s8.base.io.bytes.linked.LinkedBytes;
import com.s8.base.io.files.mime.MimeType;
import com.s8.core.arch.silicon.SiException;
import com.s8.core.web.carbon.core.ContainerModule;
import com.s8.core.web.carbon.core.FileDiskTask;
import com.s8.core.web.carbon.elements.CachePolicy;
import com.s8.core.web.carbon.elements.Payload;
import com.s8.core.web.carbon.elements.WebDiskElement;
import com.s8.core.web.helium.http2.HTTP2_Status;

/**
 * 
 * @author pierreconvert
 *
 */
public class BasicWebElement extends WebDiskElement {


	
	private final MimeType mimeType;
	
	private int fragmentLength;

	private Path path;



	/**
	 * 
	 */
	public BasicWebElement(ContainerModule module,
			MimeType mimeType,
			String webPathname, 
			Path path, 
			CachePolicy cachePolicy, 
			int fragmentLength) {
		super(module, webPathname, cachePolicy);
		
		this.mimeType = mimeType;
		this.path = path;
		this.fragmentLength = fragmentLength;
	}



	/*
	private boolean hasBeenModified() {
		lock.lock();
		File file = path.toFile();
		long currentTimestamp = file.lastModified();
		boolean hasBeenModified = currentTimestamp>timestamp;
		lock.unlock();
		return hasBeenModified;
	}
	 */



	@Override
	public void compute() {
		getAppEngine().pushAsyncTask(new LoadTask(path, fragmentLength));
	}






	public Path getPath() {
		return path;
	}


	private class LoadTask extends FileDiskTask {

		/**
		 * 
		 * @param path
		 * @param fragmentLength
		 * @throws IOException
		 */
		public LoadTask(Path path, int fragmentLength) {
			super(module, path, fragmentLength);
		}

		@Override
		public void onLoadedSuccessfully(LinkedBytes bytes) {
			switchToSuccessful(new Payload(bytes));
		}

		@Override
		public void onNotFound() {
			switchToError(new SiException(HTTP2_Status.NOT_FOUND.code, "failed to find resource"));
		}

		@Override
		public void onFailedLoad() {
			switchToError(new SiException(HTTP2_Status.BAD_REQUEST.code, "failed to find resource"));
		}

		@Override
		public String describe() {
			return "(Carbon) LOAD_WEB_ASSET task";
		}
	}	


	@Override
	public void reset() {

		/*
		lock.lock();
		clearCache();
		status = null;
		state = WebAssetState.NOT_INITIATED;

		lock.unlock();
		 */

		switchToNotInitiated();

		// notify watchers
		if(watchers!=null) {
			watchers.forEach(watcher -> watcher.reset());
		}
	}


	@Override
	public String toString() {
		return getTypeName()+" "+getWebPathname()+" ("+path.toString()+")";
	}



	private String getTypeName() {
		return mimeType.name();
	}



	@Override
	public MimeType getMimeType() {
		return mimeType;
	}


}
