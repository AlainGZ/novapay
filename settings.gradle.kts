rootProject.name = "novapay"


include(
    "domain:model",
    "domain:usecase",
    "infrastructure:entry-points:reactive-web",
    "application:app-service",
)