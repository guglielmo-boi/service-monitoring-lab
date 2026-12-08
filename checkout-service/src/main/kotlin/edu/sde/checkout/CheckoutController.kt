package edu.sde.checkout

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.bind.annotation.*
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.server.ResponseStatusException
import java.net.http.HttpClient
import java.time.Duration

data class Product(val id: String, val name: String, val priceCents: Int)
data class ShippingQuote(val zone: String, val feeCents: Int)
data class CheckoutQuote(val productId: String, val quantity: Int, val subtotalCents: Int,
                         val shippingCents: Int, val totalCents: Int, val currency: String = "EUR")

@RestController
class CheckoutController(
    @Value("\${catalog.url:http://catalog-service:8080}") catalogUrl: String,
    @Value("\${shipping.url:http://shipping-service:8080}") shippingUrl: String
) {
    private fun client(url: String): RestClient {
        val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()
        val factory = JdkClientHttpRequestFactory(http)
        factory.setReadTimeout(Duration.ofSeconds(3))
        return RestClient.builder().baseUrl(url).requestFactory(factory).build()
    }
    private val catalog = client(catalogUrl)
    private val shipping = client(shippingUrl)

    // TODO Exercise 2: create an OpenTelemetry counter for successful checkout quotes.

    @GetMapping("/checkout-quotes")
    fun quote(@RequestParam("productId", defaultValue = "p1") productId: String,
              @RequestParam("quantity", defaultValue = "1") quantity: Int,
              @RequestParam("zone", defaultValue = "local") zone: String,
              @RequestParam("scenario", defaultValue = "normal") scenario: String): CheckoutQuote {
        if (quantity !in 1..100 || zone !in setOf("local", "remote") ||
            scenario !in setOf("normal", "slow", "failure")) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quote parameters")
        }
        try {
            val product = catalog.get().uri("/products/{id}", productId)
                .retrieve().body(Product::class.java) ?: error("Empty catalog response")
            val delivery = shipping.get().uri { b -> b.path("/shipping-quotes")
                .queryParam("zone", zone).queryParam("scenario", scenario).build() }
                .retrieve().body(ShippingQuote::class.java) ?: error("Empty shipping response")
            val subtotal = quantity * product.priceCents
            // TODO Exercise 2: count a successful quote.
            return CheckoutQuote(productId, quantity, subtotal, delivery.feeCents, subtotal + delivery.feeCents)
        } catch (e: RestClientResponseException) {
            if (e.statusCode.value() == 404) {
                throw ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown product", e)
            }
            throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dependency returned an error", e)
        } catch (e: ResourceAccessException) {
            throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Dependency unavailable or timed out", e)
        }
    }
}
