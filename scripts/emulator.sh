#!/usr/bin/env bash
# Compatible with the Bash 3.2 shipped with macOS.
set -euo pipefail

action=$1
android_cli=$2
emulator_sdk=$3
adb=$4
selected_avd=$5
cli=("$android_cli")
if [ -n "$emulator_sdk" ]; then
    cli+=("--sdk=$emulator_sdk")
fi

case "$action" in
    start|stop) ;;
    *) printf 'Ação inválida: %s\n' "$action" >&2; exit 1 ;;
esac

if [ -z "$selected_avd" ]; then
    candidates=()
    if [ "$action" = start ]; then
        avds=$("${cli[@]}" emulator list)
        while IFS= read -r name; do
            name=${name%$'\r'}
            [ -z "$name" ] || candidates+=("$name")
        done <<< "$avds"
    else
        devices=$("$adb" devices)
        while read -r serial state rest; do
            if [[ "$serial" == emulator-* && "$state" == device ]]; then
                response=$("$adb" -s "$serial" emu avd name)
                name=${response%%$'\n'*}
                name=${name%$'\r'}
                [ -z "$name" ] || candidates+=("$name")
            fi
        done <<< "$devices"
    fi

    count=${#candidates[@]}
    if [ "$count" -eq 0 ]; then
        if [ "$action" = stop ]; then
            printf 'Nenhum emulador online para desligar.\n'
            exit 0
        fi
        printf 'Nenhum AVD encontrado. Crie um pelo Android CLI ou Device Manager.\n' >&2
        exit 1
    elif [ "$count" -eq 1 ]; then
        selected_avd=${candidates[0]}
    else
        printf 'Escolha o emulador:\n'
        for ((i = 0; i < count; i++)); do
            printf '  %d) %s\n' "$((i + 1))" "${candidates[$i]}"
        done
        if [ ! -t 0 ]; then
            printf 'Há várias opções. Execute make emulator-%s AVD=nome.\n' "$action" >&2
            exit 1
        fi
        read -r -p 'Número (Ctrl+C para cancelar): ' choice
        case "$choice" in
            ''|*[!0-9]*) printf 'Opção inválida.\n' >&2; exit 1 ;;
        esac
        selected_avd=''
        for ((i = 0; i < count; i++)); do
            if [ "$choice" = "$((i + 1))" ]; then
                selected_avd=${candidates[$i]}
            fi
        done
        if [ -z "$selected_avd" ]; then
            printf 'Opção inválida.\n' >&2
            exit 1
        fi
    fi
fi

printf 'Emulador: %s\n' "$selected_avd"
exec "${cli[@]}" emulator "$action" "$selected_avd"
