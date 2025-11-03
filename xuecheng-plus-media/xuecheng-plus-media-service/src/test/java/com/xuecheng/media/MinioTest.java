package com.xuecheng.media;

import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import org.apache.commons.compress.utils.IOUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description 测试MinIO
 * @author Mr.M
 * @date 2022/9/11 21:24
 * @version 1.0
 */
public class MinioTest {

    static MinioClient minioClient =
            MinioClient.builder()
                    .endpoint("http://124.70.10.179:9000")
                    .credentials("minioadmin", "minioadmin")
                    .build();

    //上传文件
    @Test
    public  void upload() {
        try {
            UploadObjectArgs testbucket = UploadObjectArgs.builder()
                    .bucket("testbucket")
//                    .object("test001.mp4")
                    .object("001/test001.png")//添加子目录
                    .filename("C:/Users/16652/Pictures/Screenshots/music.png")
                    .contentType("image/png")//默认根据扩展名确定文件内容类型，也可以指定
                    .build();
            minioClient.uploadObject(testbucket);
            System.out.println("上传成功");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("上传失败");
        }

    }
    //删除文件
    @Test
    public void delete(){
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket("testbucket")
                            .object("001/test001.png")
                            .build());
            System.out.println("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("删除失败");
        }
    }

    //查询文件
    @Test
    public void getFile() {
        GetObjectArgs getObjectArgs = GetObjectArgs.builder().bucket("testbucket").object("001/test001.png").build();
        try(
                FilterInputStream inputStream = minioClient.getObject(getObjectArgs);
                FileOutputStream outputStream = new FileOutputStream(new File("C:/Users/16652/Pictures/Screenshots/music1.png"));
        ) {
            IOUtils.copy(inputStream,outputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //将分块文件上传至minio
    @Test
    public void uploadChunk() {
        String chunkFolderPath = "D:/16652/java/minio/chunk/";
        File chunkFolder = new File(chunkFolderPath);

        // 检查文件夹是否存在且是一个目录
        if (!chunkFolder.exists() || !chunkFolder.isDirectory()) {
            System.out.println("分块文件夹路径不正确或不存在！");
            return;
        }

        // 获取分块文件数组
        File[] files = chunkFolder.listFiles();
        if (files == null) {
            System.out.println("分块文件夹为空或读取失败！");
            return;
        }

        // (可选，但强烈建议) 对文件进行排序，确保按 0, 1, 2... 的顺序上传
        Arrays.sort(files, Comparator.comparingInt(f -> Integer.parseInt(f.getName())));


        // 遍历文件并上传
        for (File file : files) {
            try {
                // 直接从文件名构建对象名，这更简单且不会出错
                String objectName = "chunk/" + file.getName();

                UploadObjectArgs uploadObjectArgs = UploadObjectArgs.builder()
                        .bucket("testbucket")
                        .object(objectName) // 使用修正后的对象名
                        .filename(file.getAbsolutePath())
                        .build();

                minioClient.uploadObject(uploadObjectArgs);
                System.out.println("成功上传分块: " + objectName);

            } catch (Exception e) {
                System.err.println("上传分块 " + file.getName() + " 失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    //合并文件，要求分块文件最小5M
    @Test
    public void test_merge() throws Exception {
        List<ComposeSource> sources = Stream.iterate(0, i -> ++i)
                .limit(3)
                .map(i -> ComposeSource.builder()
                        .bucket("testbucket")
                        .object("chunk/".concat(Integer.toString(i)))
                        .build())
                .collect(Collectors.toList());

        ComposeObjectArgs composeObjectArgs = ComposeObjectArgs
                .builder()
                .bucket("testbucket")
                .object("merge01.mp4")
                .sources(sources).build();
        minioClient.composeObject(composeObjectArgs);

    }
    //清除分块文件
    @Test
    public void test_removeObjects(){
        //合并分块完成将分块文件清除
        List<DeleteObject> deleteObjects = Stream.iterate(0, i -> ++i)
                .limit(3)
                .map(i -> new DeleteObject("chunk/".concat(Integer.toString(i))))
                .collect(Collectors.toList());

        RemoveObjectsArgs removeObjectsArgs = RemoveObjectsArgs.builder().bucket("testbucket").objects(deleteObjects).build();
        Iterable<Result<DeleteError>> results = minioClient.removeObjects(removeObjectsArgs);
        results.forEach(r->{
            DeleteError deleteError = null;
            try {
                deleteError = r.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

}