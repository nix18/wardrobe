package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.core.vector.*
import org.junit.Test
import kotlin.test.*

class PieceSearchTest {
    private val catalog = CategoryCatalog(DefaultTaxonomy.all(0))
    private fun garment(parts: List<TryOnPart>) = Garment("g", "整套搭配", tryOn = TryOnSpec(detected = parts), createdAt = 0, updatedAt = 0)
    @Test fun headbandDescriptionIsSearchableWithoutSharingShirtColour() {
        val g = GarmentClassification.normalize(garment(listOf(
            TryOnPart(GarmentType.TOP, name = "白色衬衫", id = "shirt", tags = GarmentTags.of(TagDimension.COLOR to listOf("白色"))),
            TryOnPart(GarmentType.ACCESSORY, name = "蓝色星星饰品", description = "蓝色发箍，顶部星星装饰", id = "band", categoryId = "cat-headband", tags = GarmentTags.of(TagDimension.COLOR to listOf("蓝色"))),
        )), catalog)
        val docs = SearchDocumentFactory.documents(g, catalog)
        for (q in listOf("发箍", "头箍", "headband")) {
            assertEquals(listOf("band"), docs.filter { SearchDocumentFactory.lexicalMatch(it, SearchDocumentFactory.terms(SearchQuery(text=q))) }.map { it.part?.id })
        }
        assertFalse(docs.any { SearchDocumentFactory.lexicalMatch(it, SearchDocumentFactory.terms(SearchQuery(text="白色发箍"))) })
        assertTrue(docs.any { SearchDocumentFactory.lexicalMatch(it, SearchDocumentFactory.terms(SearchQuery(text="蓝色发箍"))) })
        assertTrue(catalog.matches(g.tryOn.detected[1].categoryId, setOf("cat-accessory")))
        assertTrue("cat-headband" in g.categoryIds && "cat-accessory" in g.categoryIds)
    }
    @Test fun editsUpdateOnlyTheirPieceDocumentAndRemovalDropsIt() {
        val p = TryOnPart(GarmentType.ACCESSORY, name="发箍", id="p", categoryId="cat-headband")
        val original = SearchDocumentFactory.documents(garment(listOf(p)),catalog)
        val changed = SearchDocumentFactory.documents(garment(listOf(p.copy(description="珍珠蝴蝶结"))),catalog)
        assertEquals(original[0].document.fingerprint(),changed[0].document.fingerprint())
        assertNotEquals(original[1].document.fingerprint(),changed[1].document.fingerprint())
        assertEquals(1,SearchDocumentFactory.documents(garment(emptyList()),catalog).size)
    }
    @Test fun normalizationKeepsDisabledPiecesSearchableAndClassificationSingle() {
        val g = GarmentClassification.normalize(garment(listOf(TryOnPart(GarmentType.ACCESSORY,name="珍珠头箍",id="a",enabled=false))),catalog)
        assertEquals("cat-headband",g.tryOn.detected.single().categoryId)
        assertFalse(g.tryOn.detected.single().enabled)
        assertTrue(TryOnResolver.resolveParts(g.tryOn,emptyList(),g.tags).isEmpty())
        assertEquals(2,SearchDocumentFactory.documents(g,catalog).size)
        assertEquals(g,GarmentClassification.normalize(g,catalog))
    }
    @Test fun historyStoresTheActualSelectedPieceInsteadOfTheParentName() {
        val part=TryOnPart(GarmentType.ACCESSORY,name="蓝色发箍",id="p",categoryId="cat-headband")
        val selected=WornGarment("g",part.type,part.id,part,"images/source.jpg")
        val history=Outfit("o","试穿",garmentIds=listOf("g"),garmentSelection=listOf(selected),createdAt=0,updatedAt=0)
        assertEquals("蓝色发箍",history.worn.single().snapshot?.name)
        assertEquals("images/source.jpg",history.worn.single().sourceFile)
        assertEquals("p",history.worn.single().partId)
    }
}
