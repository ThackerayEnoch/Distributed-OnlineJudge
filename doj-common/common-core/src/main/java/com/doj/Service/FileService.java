package com.doj.Service;

import com.doj.model.ImageData;

public interface FileService {
    ImageData getCachedImageData(String parentPath, String fileName) ;
}
