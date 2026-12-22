rootProject.name = "novapay"


include(
    "domain:model",
    "domain:usecase",
    "infrastructure:entry-points:reactive-web",
    "infrastructure:driven-adapters:r2dbc-postgresql",
    "application:app-service",
)