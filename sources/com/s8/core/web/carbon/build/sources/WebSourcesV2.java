package com.s8.core.web.carbon.build.sources;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import com.s8.base.io.files.mime.MimeType;
import com.s8.core.web.carbon.assets.CachePolicy;
import com.s8.core.web.carbon.assets.WebAsset;
import com.s8.core.web.carbon.assets.basics.BasicWebAsset;
import com.s8.core.web.carbon.build.CarbonBuildContext;
import com.s8.meta.environment.S8Env;
import com.s8.meta.modular.S8WebSources;

public class WebSourcesV2 {
	
	private final Path localPath;
	
	private final boolean isVerbose;
	
	private CachePolicy cachePolicy;
	
	
	/**
	 * 
	 * @param webSources
	 * @throws IOException
	 */
	public WebSourcesV2(S8WebSources webSources) throws IOException{
		
		
		localPath = webSources.getLocalPath();
		
		cachePolicy = CachePolicy.getAuto(S8Env.LOCAL.getMode());

		isVerbose = webSources.isVerbose();
	}

	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public void build(CarbonBuildContext context) throws Exception {

		// register directory and sub-directories
		
		Files.walkFileTree(localPath, new FileVisitor<Path>() {

			@Override
			public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs)
					throws IOException {
				context.getUpdater().register(path);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) throws IOException {
				
				if(Files.isRegularFile(path)){
					Path relativePath = localPath.relativize(path);
					String fileWebPathname = '/' + relativePath.toString();
					capture(context, fileWebPathname, path);
				}
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFileFailed(Path path, IOException exception) throws IOException {
				if(isVerbose) {
					System.out.println("Failed to load file: "+path);
				}
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult postVisitDirectory(Path dir, IOException exception) throws IOException {
				return FileVisitResult.CONTINUE;
			}
		});

		/* </filters> */

	}
	
	
	/**
	 * 
	 * @param context
	 * @param webPathname
	 * @param localPath
	 * @throws IOException 
	 */
	private void capture(CarbonBuildContext context, String webPathname, Path localPath) throws IOException {
		if(!context.isWebPathnameRegistered(webPathname)) {
			
			MimeType mimeType = MimeType.parseFilename(webPathname);
			if(mimeType == null) { mimeType = MimeType.TEXT; }

			int fragmentLength = 2048;
			try {
				long size = Files.size(localPath);
				fragmentLength = (int) size + 256;
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			// build asset
			WebAsset asset = createAsset(context, mimeType, webPathname, localPath, fragmentLength);
			
			// advertise
			if(isVerbose) {
				System.out.println("> new asset captured: "+asset);
			}
			
			// append the asset
			context.getContainer().appendAsset(webPathname, asset);
			for(String variant : mimeType.getPathnameVariants(webPathname)) {
				context.getContainer().appendAsset(variant, asset);
			}
			
			context.getUpdater().appendWatched(localPath, asset);
		}
	}
	

	/**
	 * 
	 * @param context
	 * @param mimeType
	 * @param webPathname
	 * @param localPath
	 * @param fragmentLength
	 * @return
	 */
	private WebAsset createAsset(CarbonBuildContext context, MimeType mimeType, String webPathname, Path localPath, int fragmentLength) {
		return new BasicWebAsset(context.getContainer(), 
				mimeType,
				webPathname, 
				localPath, 
				cachePolicy, fragmentLength);
	}
	
}
