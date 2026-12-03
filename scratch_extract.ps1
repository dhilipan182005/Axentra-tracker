$homePath = [System.Environment]::GetFolderPath('UserProfile')
$base = Join-Path $homePath ".gemini\antigravity-ide\brain\6c445d62-0d8f-48eb-9942-b2545957975f"
$fullPath = Join-Path $base ".system_generated\logs\transcript_full.jsonl"
$lines = Get-Content -LiteralPath $fullPath
foreach ($line in $lines) {
    if ($line -like '*FIX PROMPT FOR ANTIGRAVITY*') {
        $json = $line | ConvertFrom-Json
        if ($json.type -eq 'USER_INPUT') {
            [System.IO.File]::WriteAllText('f:\attendance\fix_prompt.txt', $json.content)
            Write-Host "Found and saved to f:\attendance\fix_prompt.txt"
            break
        }
    }
}
