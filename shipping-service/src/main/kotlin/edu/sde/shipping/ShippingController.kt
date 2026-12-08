package edu.sde.shipping

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

data class ShippingQuote(val zone: String, val feeCents: Int)

@RestController
class ShippingController {
    @GetMapping("/shipping-quotes")
    fun quote(@RequestParam("zone", defaultValue = "local") zone: String,
              @RequestParam("scenario", defaultValue = "normal") scenario: String): ShippingQuote {
        val fee = when (zone) {
            "local" -> 300
            "remote" -> 900
            else -> throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown zone")
        }
        // Lab-only fault injection. No third-party service or random failures.
        when (scenario) {
            "normal" -> Thread.sleep(30)
            "slow" -> Thread.sleep(800)
            "failure" -> throw ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulated outage")
            else -> throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown scenario")
        }
        return ShippingQuote(zone, fee)
    }
}
