package com.navin.luxegems.data.mapper

import com.navin.luxegems.data.local.entity.BannerEntity
import com.navin.luxegems.data.local.entity.CategoryEntity
import com.navin.luxegems.data.local.entity.EnquiryEntity
import com.navin.luxegems.data.local.entity.ProductEntity
import com.navin.luxegems.data.local.entity.RecentlyViewedEntity
import com.navin.luxegems.data.local.entity.WishlistEntity
import com.navin.luxegems.data.remote.dto.BannerDto
import com.navin.luxegems.data.remote.dto.CategoryDto
import com.navin.luxegems.data.remote.dto.EnquiryDto
import com.navin.luxegems.data.remote.dto.ProductDto
import com.navin.luxegems.domain.enums.MetalType
import com.navin.luxegems.domain.enums.StoneType
import com.navin.luxegems.domain.enums.StockStatus
import com.navin.luxegems.domain.model.Banner
import com.navin.luxegems.domain.model.Enquiry
import com.navin.luxegems.domain.model.JewelryCategory
import com.navin.luxegems.domain.model.JewelryProduct
import com.navin.luxegems.domain.model.WishlistItem
import com.navin.luxegems.domain.util.ProductImageFallbacks

object ProductMapper {

    fun dtoToEntity(dto: ProductDto): ProductEntity = ProductEntity(
        id = dto.id,
        name = dto.name,
        brand = dto.brand,
        category_id = dto.categoryId,
        category_name = dto.categoryName,
        price = dto.price,
        original_price = dto.originalPrice,
        discount_percent = dto.discountPercent,
        description = dto.description,
        highlights = dto.highlights,
        specifications = dto.specifications,
        images = dto.images,
        thumbnail_url = dto.thumbnailUrl,
        metal_type = parseMetalType(dto.metalType),
        stone_type = parseStoneType(dto.stoneType),
        stock_status = parseStockStatus(dto.stockStatus),
        available_sizes = dto.availableSizes,
        weight = dto.weight,
        is_featured = dto.isFeatured,
        is_new_arrival = dto.isNewArrival,
        is_best_seller = dto.isBestSeller,
        is_wedding_collection = dto.isWeddingCollection,
        rating = dto.rating,
        review_count = dto.reviewCount,
        tags = dto.tags,
        care_instructions = dto.careInstructions,
        created_at = dto.createdAt,
        updated_at = dto.updatedAt,
    )

    fun entityToDomain(entity: ProductEntity): JewelryProduct {
        val thumbnail = ProductImageFallbacks.resolve(
            entity.thumbnail_url,
            entity.images,
            entity.category_id,
        )
        val gallery = ProductImageFallbacks.resolveGallery(
            entity.thumbnail_url,
            entity.images,
            entity.category_id,
        )
        return JewelryProduct(
        id = entity.id,
        name = entity.name,
        brand = entity.brand,
        categoryId = entity.category_id,
        categoryName = entity.category_name,
        price = entity.price,
        originalPrice = entity.original_price,
        discountPercent = entity.discount_percent,
        description = entity.description,
        highlights = entity.highlights,
        specifications = entity.specifications,
        images = gallery,
        thumbnailUrl = thumbnail,
        metalType = entity.metal_type,
        stoneType = entity.stone_type,
        stockStatus = entity.stock_status,
        availableSizes = entity.available_sizes,
        weight = entity.weight,
        isFeatured = entity.is_featured,
        isNewArrival = entity.is_new_arrival,
        isBestSeller = entity.is_best_seller,
        isWeddingCollection = entity.is_wedding_collection,
        rating = entity.rating,
        reviewCount = entity.review_count,
        tags = entity.tags,
        careInstructions = entity.care_instructions,
        createdAt = entity.created_at,
        updatedAt = entity.updated_at,
    )
    }

    fun domainToEntity(product: JewelryProduct): ProductEntity = ProductEntity(
        id = product.id,
        name = product.name,
        brand = product.brand,
        category_id = product.categoryId,
        category_name = product.categoryName,
        price = product.price,
        original_price = product.originalPrice,
        discount_percent = product.discountPercent,
        description = product.description,
        highlights = product.highlights,
        specifications = product.specifications,
        images = product.images,
        thumbnail_url = product.thumbnailUrl,
        metal_type = product.metalType,
        stone_type = product.stoneType,
        stock_status = product.stockStatus,
        available_sizes = product.availableSizes,
        weight = product.weight,
        is_featured = product.isFeatured,
        is_new_arrival = product.isNewArrival,
        is_best_seller = product.isBestSeller,
        is_wedding_collection = product.isWeddingCollection,
        rating = product.rating,
        review_count = product.reviewCount,
        tags = product.tags,
        care_instructions = product.careInstructions,
        created_at = product.createdAt,
        updated_at = product.updatedAt,
    )

    private fun parseMetalType(raw: String): MetalType =
        runCatching { MetalType.valueOf(raw.uppercase().replace(' ', '_')) }
            .getOrElse {
                MetalType.entries.find { it.displayName.equals(raw, ignoreCase = true) }
                    ?: MetalType.GOLD_18K
            }

    private fun parseStoneType(raw: String): StoneType =
        runCatching { StoneType.valueOf(raw.uppercase().replace(' ', '_')) }
            .getOrElse {
                StoneType.entries.find { it.displayName.equals(raw, ignoreCase = true) }
                    ?: StoneType.NO_STONE
            }

    private fun parseStockStatus(raw: String): StockStatus =
        runCatching { StockStatus.valueOf(raw.uppercase().replace(' ', '_')) }
            .getOrElse {
                StockStatus.entries.find { it.displayName.equals(raw, ignoreCase = true) }
                    ?: StockStatus.IN_STOCK
            }
}

object CategoryMapper {

    fun dtoToEntity(dto: CategoryDto): CategoryEntity = CategoryEntity(
        id = dto.id,
        name = dto.name,
        icon_url = dto.iconUrl,
        banner_url = dto.bannerUrl,
        description = dto.description,
        display_order = dto.displayOrder,
        product_count = dto.productCount,
        is_wedding_category = dto.isWeddingCategory,
    )

    fun entityToDomain(entity: CategoryEntity): JewelryCategory = JewelryCategory(
        id = entity.id,
        name = entity.name,
        iconUrl = entity.icon_url.takeIf { it.isNotBlank() }
            ?: ProductImageFallbacks.forCategory(entity.id),
        bannerUrl = entity.banner_url?.takeIf { it.isNotBlank() }
            ?: ProductImageFallbacks.forCategory(entity.id),
        description = entity.description,
        displayOrder = entity.display_order,
        productCount = entity.product_count,
        isWeddingCategory = entity.is_wedding_category,
    )
}

object BannerMapper {

    fun dtoToEntity(dto: BannerDto): BannerEntity = BannerEntity(
        id = dto.id,
        image_url = dto.imageUrl,
        title = dto.title,
        subtitle = dto.subtitle,
        button_text = dto.buttonText,
        link_type = dto.linkType,
        link_id = dto.linkId,
        display_order = dto.displayOrder,
    )

    fun entityToDomain(entity: BannerEntity): Banner = Banner(
        id = entity.id,
        imageUrl = entity.image_url.takeIf { it.isNotBlank() }
            ?: ProductImageFallbacks.forCategory(entity.link_id.orEmpty()),
        title = entity.title,
        subtitle = entity.subtitle,
        buttonText = entity.button_text,
        linkType = entity.link_type,
        linkId = entity.link_id,
        displayOrder = entity.display_order,
    )
}

object EnquiryMapper {

    fun dtoToEntity(dto: EnquiryDto): EnquiryEntity = EnquiryEntity(
        id = dto.id,
        product_id = dto.productId,
        product_name = dto.productName,
        product_price = dto.productPrice,
        customer_name = dto.customerName,
        customer_phone = dto.customerPhone,
        customer_email = dto.customerEmail,
        ring_size = dto.ringSize,
        message = dto.message,
        status = dto.status,
        created_at = dto.createdAt,
    )

    fun entityToDomain(entity: EnquiryEntity): Enquiry = Enquiry(
        id = entity.id,
        productId = entity.product_id,
        productName = entity.product_name,
        productPrice = entity.product_price,
        customerName = entity.customer_name,
        customerPhone = entity.customer_phone,
        customerEmail = entity.customer_email,
        ringSize = entity.ring_size,
        message = entity.message,
        status = entity.status,
        createdAt = entity.created_at,
    )

    fun domainToDto(enquiry: Enquiry): EnquiryDto = EnquiryDto(
        id = enquiry.id,
        productId = enquiry.productId,
        productName = enquiry.productName,
        productPrice = enquiry.productPrice,
        customerName = enquiry.customerName,
        customerPhone = enquiry.customerPhone,
        customerEmail = enquiry.customerEmail,
        ringSize = enquiry.ringSize,
        message = enquiry.message,
        status = enquiry.status,
        createdAt = enquiry.createdAt,
    )

    fun domainToEntity(enquiry: Enquiry): EnquiryEntity = EnquiryEntity(
        id = enquiry.id,
        product_id = enquiry.productId,
        product_name = enquiry.productName,
        product_price = enquiry.productPrice,
        customer_name = enquiry.customerName,
        customer_phone = enquiry.customerPhone,
        customer_email = enquiry.customerEmail,
        ring_size = enquiry.ringSize,
        message = enquiry.message,
        status = enquiry.status,
        created_at = enquiry.createdAt,
    )
}

object WishlistMapper {

    fun entityToDomain(entity: WishlistEntity): WishlistItem = WishlistItem(
        productId = entity.product_id,
        productName = entity.product_name,
        thumbnailUrl = entity.thumbnail_url,
        price = entity.price,
        metalType = entity.metal_type,
        stoneType = entity.stone_type,
        addedAt = entity.added_at,
    )

    fun domainToEntity(item: WishlistItem): WishlistEntity = WishlistEntity(
        product_id = item.productId,
        product_name = item.productName,
        thumbnail_url = item.thumbnailUrl,
        price = item.price,
        metal_type = item.metalType,
        stone_type = item.stoneType,
        added_at = item.addedAt,
    )
}

object RecentlyViewedMapper {

    fun toEntity(productId: String, viewedAt: Long = System.currentTimeMillis()): RecentlyViewedEntity =
        RecentlyViewedEntity(product_id = productId, viewed_at = viewedAt)
}
