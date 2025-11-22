package com.s8.core.web.carbon.core;

import com.s8.core.arch.silicon.async.AsyncSiTask;
import com.s8.core.arch.silicon.async.MthProfile;

public abstract class CarbonDiskTask implements AsyncSiTask {

	public final ContainerModule service;
	
	@Override
	public MthProfile profile() {
		return MthProfile.IO_LOCAL_DISK;
	}
	

	public CarbonDiskTask(ContainerModule service){
		super();
		this.service = service;
	}
	
	

}
