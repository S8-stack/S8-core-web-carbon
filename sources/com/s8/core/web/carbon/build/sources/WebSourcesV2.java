package com.s8.core.web.carbon.build.sources;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import com.s8.base.io.files.mime.MimeType;
import com.s8.base.io.xml.annotations.XML_SetElement;
import com.s8.core.web.carbon.assets.CachePolicy;
import com.s8.core.web.carbon.assets.WebAsset;
import com.s8.core.web.carbon.assets.basics.BasicWebAsset;
import com.s8.core.web.carbon.build.CarbonBuildContext;
import com.s8.core.web.carbon.syntax.CarbonSyntax;
import com.s8.meta.environment.S8Env;
import com.s8.meta.modular.S8Module;

public class WebSourcesV2 {



	private String sourcesRelativeWebPathname = CarbonSyntax.ROOT_WEB_PATHNAME;

	@XML_SetElement(name = "root-web-path")
	public void setWebPathname(String pathname) {
		this.sourcesRelativeWebPathname = pathname;
	}

	
	private final String webPathname;
	
	private final Path localPath;
	
	private CachePolicy cachePolicy;
	
	public WebSourcesV2(S8Module module) throws IOException{
		
		webPathname =  module.getWebPathname();
		
		localPath = module.getWebSourcesLocalPath().resolve(webPathname);
		
		cachePolicy = CachePolicy.getAuto(S8Env.LOCAL.getMode());
	}


	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public void build(CarbonBuildContext context) throws Exception {


		String sourcesWebPathname = webPathname.concat(this.sourcesRelativeWebPathname);
		Path sourcesLocalPath = localPath;


		// register directory and sub-directories

		
		Files.walkFileTree(sourcesLocalPath, new FileVisitor<Path>() {

			@Override
			public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs)
					throws IOException {
				context.getUpdater().register(path);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) throws IOException {
				
				if(Files.isRegularFile(path)){
					Path relativePath = sourcesLocalPath.relativize(path);
					String fileWebPathname = sourcesWebPathname + relativePath.toString();
					capture(context, fileWebPathname, path);
				}
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFileFailed(Path path, IOException exception) throws IOException {
				if(context.isVerbose()) {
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
	 */
	private void capture(CarbonBuildContext context, String webPathname, Path localPath) {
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
			if(context.isVerbose()) {
				System.out.println("> new asset captured: "+asset);
			}
			
			// append the asset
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
