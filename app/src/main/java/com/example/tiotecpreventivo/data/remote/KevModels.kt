package com.example.tiotecpreventivo.data.remote

import com.google.gson.annotations.SerializedName

data class KevCatalogResponse(
    @SerializedName("catalogVersion")
    val catalogVersion: String,

    @SerializedName("dateReleased")
    val dateReleased: String,

    @SerializedName("count")
    val count: Int,

    @SerializedName("vulnerabilities")
    val vulnerabilities: List<KevVulnerability>
)

data class KevVulnerability(
    @SerializedName("cveID")
    val cveId: String,

    @SerializedName("vendorProject")
    val proveedor: String,

    @SerializedName("product")
    val producto: String,

    @SerializedName("vulnerabilityName")
    val nombre: String,

    @SerializedName("dateAdded")
    val fechaAgregada: String,

    @SerializedName("shortDescription")
    val descripcion: String,

    @SerializedName("requiredAction")
    val accionRequerida: String,

    @SerializedName("dueDate")
    val fechaLimite: String,

    @SerializedName("knownRansomwareCampaignUse")
    val usoRansomware: String,

    @SerializedName("notes")
    val notas: String?
)