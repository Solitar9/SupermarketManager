import { Utils } from '@/shared/utils';
import { Injectable, signal } from '@angular/core';

const STORAGE_KEY = 'sound-setting';

// Loa báo tiền về: tiếng "ting" rồi đọc số tiền bằng giọng của trình duyệt
@Injectable({ providedIn: 'root' })
export class SoundService {
    private saved = Utils.getLocalStorage(STORAGE_KEY);
    private audio?: AudioContext;

    enabled = signal<boolean>(this.saved.enabled ?? true);
    volume = signal<number>(this.saved.volume ?? 80); // 0 - 100

    constructor() {
        // Trình duyệt nạp danh sách giọng đọc chậm, gọi trước để lúc cần đã có
        window.speechSynthesis?.getVoices();
    }

    get vietnameseVoice(): SpeechSynthesisVoice | undefined {
        return window.speechSynthesis?.getVoices().find((voice) => voice.lang.toLowerCase().startsWith('vi'));
    }

    save(enabled: boolean, volume: number) {
        this.enabled.set(enabled);
        this.volume.set(volume);
        Utils.setLocalStorage(STORAGE_KEY, { enabled, volume });
    }

    // Trình duyệt chỉ cho phát tiếng sau khi người dùng bấm, nên gọi hàm này lúc bấm tạo mã QR
    unlock() {
        this.audio ??= new AudioContext();
        this.audio.resume();
    }

    announceReceived(amount: number) {
        if (!this.enabled()) return;
        this.ting();

        const voice = this.vietnameseVoice;
        if (!voice) return; // máy không có giọng Việt thì chỉ kêu ting, tránh đọc sai
        const speech = new SpeechSynthesisUtterance(`Đã nhận ${Math.round(amount)} đồng`);
        speech.voice = voice;
        speech.lang = voice.lang;
        speech.volume = this.volume() / 100;
        window.speechSynthesis.cancel();
        setTimeout(() => window.speechSynthesis.speak(speech), 600);
    }

    // Hai nốt ngắn tự tạo, không cần file âm thanh
    ting() {
        this.unlock();
        const audio = this.audio!;
        [880, 1318].forEach((frequency, index) => {
            const start = audio.currentTime + index * 0.18;
            const oscillator = audio.createOscillator();
            const gain = audio.createGain();
            oscillator.frequency.value = frequency;
            gain.gain.setValueAtTime(Math.max(0.0001, this.volume() / 100), start);
            gain.gain.exponentialRampToValueAtTime(0.0001, start + 0.35);
            oscillator.connect(gain).connect(audio.destination);
            oscillator.start(start);
            oscillator.stop(start + 0.35);
        });
    }
}
