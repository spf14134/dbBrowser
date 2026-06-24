import CryptoJS from 'crypto-js';

function generateRandomIv() {
  return CryptoJS.lib.WordArray.random(16);
}

export function encrypt(text) {
  try {
    const key = CryptoJS.enc.Base64.parse(import.meta.env.VITE_AES_KEY);
    const iv = generateRandomIv();
    const encrypted = CryptoJS.AES.encrypt(text, key, {
      iv: iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7,
    });
    const ivAndCipher = iv.concat(encrypted.ciphertext);
    return CryptoJS.enc.Base64.stringify(ivAndCipher);
  } catch (e) {
    console.error('Encryption error:', e);
    return text;
  }
}

export function decrypt(ciphertext) {
  try {
    const key = CryptoJS.enc.Base64.parse(import.meta.env.VITE_AES_KEY);
    const raw = CryptoJS.enc.Base64.parse(ciphertext);
    const iv = CryptoJS.lib.WordArray.create(raw.words.slice(0, 4), 16);
    const data = CryptoJS.lib.WordArray.create(raw.words.slice(4), (raw.words.length - 4) * 4);
    const cipherParams = CryptoJS.lib.CipherParams.create({ ciphertext: data });
    const decrypted = CryptoJS.AES.decrypt(cipherParams, key, {
      iv: iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7,
    });
    return decrypted.toString(CryptoJS.enc.Utf8);
  } catch (e) {
    console.error('Decryption error:', e);
    return ciphertext;
  }
}
