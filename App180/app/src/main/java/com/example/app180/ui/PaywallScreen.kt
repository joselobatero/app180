package com.example.app180.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app180.service.BillingManager

@Composable
fun PaywallScreen(billingManager: BillingManager, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    val productDetails by billingManager.productDetails.collectAsState()
    
    val isDark = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE).getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accentGreen = Color(0xFF34D399)

    val offers = productDetails?.subscriptionOfferDetails ?: emptyList()
    val monthlyOffer = offers.find { it.pricingPhases.pricingPhaseList.any { phase -> phase.billingPeriod == "P1M" } }
    val annualOffer = offers.find { it.pricingPhases.pricingPhaseList.any { phase -> phase.billingPeriod == "P1Y" } }
    
    var selectedToken by remember(offers) { mutableStateOf(annualOffer?.offerToken ?: monthlyOffer?.offerToken) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textPrimary)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Únete a 180", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textPrimary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Transforma tu vida diaria con acceso ilimitado a devocionales, comunidad y herramientas de recuperación.", fontSize = 16.sp, color = textSecondary, textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BenefitRow("Devocionales exclusivos diarios", accentGreen, textPrimary)
            BenefitRow("Rastreador de rachas y gamificación", accentGreen, textPrimary)
            BenefitRow("Comunidad privada de apoyo", accentGreen, textPrimary)
            BenefitRow("Botón de pánico (Pausa 180)", accentGreen, textPrimary)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        if (annualOffer != null) {
            val price = annualOffer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice ?: ""
            PlanCard(
                title = "Suscripción Anual",
                price = "$price / año",
                isSelected = selectedToken == annualOffer.offerToken,
                onClick = { selectedToken = annualOffer.offerToken },
                accentGreen = accentGreen,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        if (monthlyOffer != null) {
            val price = monthlyOffer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice ?: ""
            PlanCard(
                title = "Suscripción Mensual",
                price = "$price / mes",
                isSelected = selectedToken == monthlyOffer.offerToken,
                onClick = { selectedToken = monthlyOffer.offerToken },
                accentGreen = accentGreen,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                if (activity != null && selectedToken != null) {
                    billingManager.launchBillingFlow(activity, selectedToken!!)
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accentGreen),
            shape = RoundedCornerShape(28.dp),
            enabled = selectedToken != null
        ) {
            Text(if (selectedToken != null) "Suscribirse Ahora" else "Cargando planes...", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PlanCard(title: String, price: String, isSelected: Boolean, onClick: () -> Unit, accentGreen: Color, textPrimary: Color, textSecondary: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (isSelected) accentGreen.copy(alpha = 0.1f) else Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, if (isSelected) accentGreen else textSecondary.copy(alpha=0.2f)),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(price, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isSelected) accentGreen else textSecondary)
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accentGreen)
            }
        }
    }
}

@Composable
fun BenefitRow(text: String, iconColor: Color, textColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, fontSize = 16.sp, color = textColor)
    }
}
