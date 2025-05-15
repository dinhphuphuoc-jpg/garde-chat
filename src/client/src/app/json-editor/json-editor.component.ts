import { Component, forwardRef } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

@Component({
    selector: 'app-json-editor',
    templateUrl: './json-editor.component.html',
    styleUrls: ['./json-editor.component.scss'],
    providers: [
        {
            provide: NG_VALUE_ACCESSOR,
            useExisting: forwardRef(() => JsonEditorComponent),
            multi: true,
        },
    ],
})
export class JsonEditorComponent implements ControlValueAccessor {
    // Raw JSON string (bound to the textarea input)
    jsonString: string = '';

    // Flag for JSON validity
    isValidJson: boolean = true;

    // Change and touch handlers for ControlValueAccessor
    private onChange: (value: any) => void = () => {};
    private onTouched: () => void = () => {};

    // Updates the JSON value and format validity
    onJsonInput(): void {
        try {
            const formattedJson = JSON.parse(this.jsonString); // Parse and verify JSON
            this.isValidJson = true;
            this.onChange( JSON.stringify(formattedJson)); // Notify parent about the valid JSON
        } catch {
            this.isValidJson = false;
            this.onChange(null); // Notify parent about invalid JSON
        }
    }

    // Required methods for ControlValueAccessor
    writeValue(obj: any): void {
        // this.jsonString = obj ? JSON.stringify(obj, null, 2) : ''; // Format JSON input
        this.jsonString = obj ? obj : ''; // Format JSON input
    }

    prettyPrintJson(): void {
        this.jsonString = JSON.stringify(JSON.parse(this.jsonString), null, 2);
    }

    registerOnChange(fn: any): void {
        this.onChange = fn;
    }

    registerOnTouched(fn: any): void {
        this.onTouched = fn;
    }

    // Handle input blur to mark as touched
    onTouchedInput(): void {
        this.onTouched();
    }
}