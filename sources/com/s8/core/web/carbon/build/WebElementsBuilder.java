package com.s8.core.web.carbon.build;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import com.s8.base.io.files.mime.MimeType;
import com.s8.core.web.carbon.S8CoreWebCarbon;
import com.s8.core.web.carbon.elements.CachePolicy;
import com.s8.core.web.carbon.elements.WebDiskElement;
import com.s8.core.web.carbon.elements.basics.BasicWebElement;
import com.s8.meta.aluminium.modular.AlModule;

/**
 * 
 */
public class WebElementsBuilder {
	
	private final Path rootPath;

	private CachePolicy cachePolicy;
	
	private boolean isVerbose;
	
	
	
	/**
	 * 
	 * @param webSources
	 * @throws IOException
	 */
	public WebElementsBuilder(Path localPath, CachePolicy cachePolicy, boolean isVerbose) throws IOException {
		super();
		this.rootPath = localPath;
		this.cachePolicy = CachePolicy.getAuto(((AlModule) S8CoreWebCarbon.MODULE).getMode());
		this.isVerbose = isVerbose;
	}
	

	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public void build(CarbonBuildContext context) throws Exception {

		// register directory and sub-directories
		
		Files.walkFileTree(rootPath, new FileVisitor<Path>() {

			@Override
			public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs)
					throws IOException {
				context.getUpdater().register(path);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) throws IOException {
				
				if(Files.isRegularFile(path)){
					Path relativePath = rootPath.relativize(path);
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
			WebDiskElement asset = createWebElement(context, mimeType, webPathname, localPath, fragmentLength);
			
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
	private WebDiskElement createWebElement(CarbonBuildContext context, MimeType mimeType, String webPathname, Path localPath, int fragmentLength) {
		return new BasicWebElement(context.getContainer(), 
				mimeType,
				webPathname, 
				localPath, 
				cachePolicy, fragmentLength);
	}
	
}
