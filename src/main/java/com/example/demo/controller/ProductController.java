package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.model.Result;
import com.example.demo.service.ProductService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/products/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_CONTENT_TYPES = {"image/jpeg", "image/jpg", "image/png", "image/gif"};

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 获取所有商品 */
    @GetMapping
    public Result<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return Result.success(products);
    }

    /** 根据 ID 获取商品 */
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(product);
    }

    /** 创建商品 */
    @PostMapping
    public Result<Product> createProduct(@RequestBody Product product) {
        Product createdProduct = productService.createProduct(product);
        return Result.success(createdProduct);
    }

    /** 更新商品 */
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product updatedProduct = productService.updateProduct(id, product);
        if (updatedProduct == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(updatedProduct);
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success(null);
    }

    /** 根据分类获取商品 */
    @GetMapping("/category/{category}")
    public Result<List<Product>> getProductsByCategory(@PathVariable String category) {
        List<Product> products = productService.getProductsByCategory(category);
        return Result.success(products);
    }

    /** 获取相关商品 */
    @GetMapping("/related")
    public Result<List<Product>> getRelatedProducts(@RequestParam Long id) {
        List<Product> relatedProducts = productService.getRelatedProducts(id);
        return Result.success(relatedProducts);
    }

    /** 上传图片 */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "图片不能为空");
        }

        String contentType = file.getContentType();
        if (!isAllowedContentType(contentType)) {
            return Result.error(400, "只支持 JPG、PNG、GIF 格式");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error(400, "图片大小不能超过 5MB");
        }

        String filename = generateFilename(file.getOriginalFilename());
        File destFile = new File(UPLOAD_DIR + filename);

        try {
            ensureUploadDirExists();
            file.transferTo(destFile);
            return Result.success("/uploads/products/" + filename);
        } catch (IOException e) {
            return Result.error(500, "上传失败: " + e.getMessage());
        }
    }

    /** 检查文件类型是否允许 */
    private boolean isAllowedContentType(String contentType) {
        if (contentType == null) {
            return false;
        }
        for (String allowedType : ALLOWED_CONTENT_TYPES) {
            if (allowedType.equals(contentType)) {
                return true;
            }
        }
        return false;
    }

    /** 生成唯一文件名 */
    private String generateFilename(String originalFilename) {
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + ext;
    }

    /** 确保上传目录存在 */
    private void ensureUploadDirExists() {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}