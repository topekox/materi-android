// Memasang screenshot emulator (1080x2400) ke dalam bingkai HP dari Android SDK.
// Pemakaian: swift tools/bingkai.swift <screenshot.png> <hasil.png> [lebar hasil, bawaan 540]
import AppKit
import ImageIO

func gagal(_ pesan: String) -> Never {
    FileHandle.standardError.write((pesan + "\n").data(using: .utf8)!)
    exit(1)
}

func muat(_ path: String) -> CGImage {
    guard let sumber = CGImageSourceCreateWithURL(URL(fileURLWithPath: path) as CFURL, nil),
          let gambar = CGImageSourceCreateImageAtIndex(sumber, 0, nil) else { gagal("Tidak bisa membaca \(path)") }
    return gambar
}

func kanvas(_ lebar: Int, _ tinggi: Int) -> CGContext {
    let k = CGContext(data: nil, width: lebar, height: tinggi, bitsPerComponent: 8, bytesPerRow: 0,
                      space: CGColorSpace(name: CGColorSpace.sRGB)!,
                      bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)!
    k.interpolationQuality = .high
    return k
}

let arg = CommandLine.arguments
guard arg.count >= 3 else { gagal("Pemakaian: swift tools/bingkai.swift <screenshot.png> <hasil.png> [lebar]") }
let lebarHasil = arg.count > 3 ? Int(arg[3]) ?? 540 : 540

let skin = NSHomeDirectory() + "/Library/Android/sdk/skins/pixel_8/"
let layar = muat(arg[1])
let bingkai = muat(skin + "back.webp")
let topeng = muat(skin + "mask.webp")
// Posisi layar di dalam bingkai, dari file "layout" milik skin.
let x = 49, y = 55
let area = CGRect(x: 0, y: 0, width: 1080, height: 2400)
guard layar.width == 1080, layar.height == 2400 else { gagal("Screenshot harus 1080x2400") }

// Potong sudut layar dan lubang kamera sesuai topeng.
let isi = kanvas(1080, 2400)
isi.draw(layar, in: area)
isi.setBlendMode(.destinationOut)
isi.draw(topeng, in: area)

let utuh = kanvas(bingkai.width, bingkai.height)
utuh.draw(bingkai, in: CGRect(x: 0, y: 0, width: bingkai.width, height: bingkai.height))
utuh.draw(isi.makeImage()!, in: CGRect(x: x, y: bingkai.height - y - 2400, width: 1080, height: 2400))

let tinggiHasil = bingkai.height * lebarHasil / bingkai.width
let kecil = kanvas(lebarHasil, tinggiHasil)
kecil.draw(utuh.makeImage()!, in: CGRect(x: 0, y: 0, width: lebarHasil, height: tinggiHasil))
let tujuan = CGImageDestinationCreateWithURL(URL(fileURLWithPath: arg[2]) as CFURL, "public.png" as CFString, 1, nil)!
CGImageDestinationAddImage(tujuan, kecil.makeImage()!, nil)
guard CGImageDestinationFinalize(tujuan) else { gagal("Tidak bisa menulis \(arg[2])") }
