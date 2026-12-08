package edu.sde.catalog

import io.opentelemetry.api.GlobalOpenTelemetry
import io.opentelemetry.api.common.Attributes
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

data class Product(val id: String, val name: String, val priceCents: Int)

@RestController
class CatalogController {
    private val products = mapOf(
        "p1" to Product("p1", "Notebook", 500),
        "p2" to Product("p2", "Backpack", 4500)
    )

    // Example 2: manual instrumentation of a business event.
    private val lookups = GlobalOpenTelemetry.getMeter("sde.lab")
        .counterBuilder("lab.catalog.lookups")
        .setDescription("Number of catalog lookups by outcome")
        .build()

    @GetMapping("/products/{id}")
    fun product(@PathVariable("id") id: String): Product {
        val product = products[id]
        lookups.add(1, Attributes.builder()
            .put("outcome", if (product == null) "not_found" else "found").build())
        return product ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown product")
    }
}
