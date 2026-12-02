```bash
export LOCATION="eastus2"
export SUFFIX="$(date +%s)$RANDOM"
export RESOURCE_GROUP="rg-clinica-labs-${SUFFIX}"
export FOUNDRY_ACCOUNT="clinica-foundry-${SUFFIX}"
export FOUNDRY_PROJECT="clinica-project-${SUFFIX}"
export FOUNDRY_MODEL="gpt-4.1-mini"
export FOUNDRY_MODEL_VERSION="2025-04-14"

az group create --name "$RESOURCE_GROUP" --location "$LOCATION"

az cognitiveservices account create \
  --name "$FOUNDRY_ACCOUNT" \
  --resource-group "$RESOURCE_GROUP" \
  --location "$LOCATION" \
  --kind "AIServices" \
  --sku "S0" \
  --custom-domain "$FOUNDRY_ACCOUNT" \
  --assign-identity

az cognitiveservices account project create \
  --name "$FOUNDRY_ACCOUNT" \
  --resource-group "$RESOURCE_GROUP" \
  --project-name "$FOUNDRY_PROJECT" \
  --location "$LOCATION"

az cognitiveservices account deployment create \
  --name "$FOUNDRY_ACCOUNT" \
  --resource-group "$RESOURCE_GROUP" \
  --deployment-name "$FOUNDRY_MODEL" \
  --model-name "$FOUNDRY_MODEL" \
  --model-version "$FOUNDRY_MODEL_VERSION" \
  --model-format OpenAI \
  --sku-capacity 50 \
  --sku-name GlobalStandard
```