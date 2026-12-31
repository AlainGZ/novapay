rootProject.name = "novapay"


include(
    "domain:model",
    "domain:usecase",
    "infrastructure:entry-points:reactive-web",
    "infrastructure:driven-adapters:r2dbc-postgresql",
    "infrastructure:driven-adapters:dynamodb",
    "application:app-service",
)